package mtit.project.mini_upwork.service.processor.internal.submission;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.exception.*;
import mtit.project.mini_upwork.repository.model.*;
import mtit.project.mini_upwork.repository.model.enumeration.*;
import mtit.project.mini_upwork.service.dto.submission.*;
import mtit.project.mini_upwork.service.processor.ISubmissionProcessor;
import mtit.project.mini_upwork.service.provider.ISubmissionProvider;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DefaultSubmissionProcessor implements ISubmissionProcessor {
    private final ISubmissionProvider provider;

    @Override
    public JpaSubmission create(Long userId, Long milestoneId, SubmissionDto dto) {
        var contract = provider.lockContract(provider.getMilestoneContractId(milestoneId));
        requireFreelancer(contract, userId);
        requireActive(contract);
        var milestone = provider.getMilestone(milestoneId);
        if (milestone.getStatus() != MilestoneStatus.PENDING && milestone.getStatus() != MilestoneStatus.IN_PROGRESS) {
            throw new ValidationFailedException("Milestone does not allow submission");
        }
        var latest = provider.latest(milestoneId);
        if (latest.isPresent() && latest.get().getStatus() != SubmissionStatus.REVISION_REQUESTED) {
            throw new ValidationFailedException("Previous submission must have revision requested");
        }
        var submission = JpaSubmission.builder().milestoneId(milestoneId).contractId(contract.getId())
                .version(latest.map(value -> Math.addExact(value.getVersion(), 1)).orElse(1))
                .submittedByUserId(userId).note(dto.getNote()).build();
        milestone.setStatus(MilestoneStatus.IN_PROGRESS);
        milestone.setSubmittedAt(LocalDateTime.now());
        provider.saveMilestone(milestone);
        return provider.save(submission);
    }

    @Override
    public Page<JpaSubmission> history(Long userId, Long milestoneId, Pageable pageable) {
        requireParticipant(userId, provider.getMilestoneContractId(milestoneId));
        return provider.history(milestoneId, PageRequest.of(pageable.getPageNumber(),
                Math.min(pageable.getPageSize(), 100), Sort.by(Sort.Direction.DESC, "version")));
    }

    @Override
    public JpaSubmission getById(Long userId, Long id) {
        var submission = provider.getByIdOrThrow(id);
        requireParticipant(userId, submission.getContractId());
        return submission;
    }

    @Override
    public JpaSubmission approve(Long userId, Long id) {
        return review(userId, id, SubmissionStatus.APPROVED, null);
    }

    @Override
    public JpaSubmission requestRevision(Long userId, Long id, SubmissionReviewDto dto) {
        if (dto.getReviewFeedback() == null || dto.getReviewFeedback().isBlank() || dto.getReviewFeedback().length() > 20000) {
            throw new ValidationFailedException("Revision feedback is required and must not exceed 20000 characters");
        }
        return review(userId, id, SubmissionStatus.REVISION_REQUESTED, dto.getReviewFeedback());
    }

    private JpaSubmission review(Long userId, Long id, SubmissionStatus target, String feedback) {
        var contract = provider.lockContract(provider.getSubmissionContractId(id));
        if (!contract.getClientUserId().equals(userId)) {
            throw new RoleInsufficientException("Only contract client can review");
        }
        requireActive(contract);
        var submission = provider.getByIdOrThrow(id);
        requireLatestPending(submission);
        var milestone = provider.getMilestone(submission.getMilestoneId());
        if (milestone.getStatus() != MilestoneStatus.IN_PROGRESS) {
            throw new ValidationFailedException("Milestone cannot be reviewed in its current status");
        }
        var now = LocalDateTime.now();
        submission.setStatus(target);
        submission.setReviewerUserId(userId);
        submission.setReviewFeedback(feedback);
        submission.setReviewedAt(now);
        if (target == SubmissionStatus.APPROVED) {
            milestone.setStatus(MilestoneStatus.COMPLETED);
            milestone.setCompletedAt(now);
            provider.saveMilestone(milestone);
        }
        return provider.save(submission);
    }

    @Override
    public JpaSubmission requireEditable(Long userId, Long id) {
        var contract = provider.lockContract(provider.getSubmissionContractId(id));
        requireFreelancer(contract, userId);
        requireActive(contract);
        var submission = provider.getByIdOrThrow(id);
        requireLatestPending(submission);
        if (provider.getMilestone(submission.getMilestoneId()).getStatus() != MilestoneStatus.IN_PROGRESS) {
            throw new ValidationFailedException("Milestone no longer accepts files");
        }
        return submission;
    }

    private void requireParticipant(Long userId, Long contractId) {
        var contract = provider.getContract(contractId);
        if (!contract.getClientUserId().equals(userId) && !contract.getFreelancerUserId().equals(userId)) {
            throw new RoleInsufficientException("Only contract parties can access submissions");
        }
    }

    private void requireLatestPending(JpaSubmission submission) {
        if (submission.getStatus() != SubmissionStatus.PENDING || provider.latest(submission.getMilestoneId())
                .filter(latest -> latest.getId().equals(submission.getId())).isEmpty()) {
            throw new ValidationFailedException("Only the latest PENDING submission can be processed");
        }
    }

    private void requireFreelancer(JpaContract contract, Long userId) {
        if (!contract.getFreelancerUserId().equals(userId)) {
            throw new RoleInsufficientException("Only contract freelancer can submit");
        }
    }

    private void requireActive(JpaContract contract) {
        if (!"ACTIVE".equals(contract.getStatus())) {
            throw new ValidationFailedException("Contract must be ACTIVE");
        }
    }
}
