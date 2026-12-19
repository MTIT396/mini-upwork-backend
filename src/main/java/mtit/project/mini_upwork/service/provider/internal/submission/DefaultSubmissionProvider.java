package mtit.project.mini_upwork.service.provider.internal.submission;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.repository.*;
import mtit.project.mini_upwork.repository.model.*;
import mtit.project.mini_upwork.service.provider.ISubmissionProvider;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DefaultSubmissionProvider implements ISubmissionProvider {
    private final JpaSubmissionRepository submissions;
    private final JpaContractRepository contracts;
    private final JpaMilestoneRepository milestones;

    @Override
    public JpaContract getContract(Long id) {
        return contracts.findById(id).orElseThrow(() -> new ResourceNotFound("Contract not found: " + id));
    }

    @Override
    public JpaContract lockContract(Long id) {
        return contracts.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFound("Contract not found: " + id));
    }

    @Override
    public Long getMilestoneContractId(Long id) {
        return milestones.findContractIdById(id).orElseThrow(() -> new ResourceNotFound("Milestone not found: " + id));
    }

    @Override
    public JpaMilestone getMilestone(Long id) {
        return milestones.findById(id).orElseThrow(() -> new ResourceNotFound("Milestone not found: " + id));
    }

    @Override
    public Long getSubmissionContractId(Long id) {
        return submissions.findContractIdById(id).orElseThrow(() -> new ResourceNotFound("Submission not found: " + id));
    }

    @Override
    public JpaSubmission getByIdOrThrow(Long id) {
        return submissions.findById(id).orElseThrow(() -> new ResourceNotFound("Submission not found: " + id));
    }

    @Override
    public Optional<JpaSubmission> latest(Long milestoneId) {
        return submissions.findFirstByMilestoneIdOrderByVersionDesc(milestoneId);
    }

    @Override
    public Page<JpaSubmission> history(Long milestoneId, Pageable pageable) {
        return submissions.findByMilestoneId(milestoneId, pageable);
    }

    @Override
    public JpaSubmission save(JpaSubmission submission) {
        return submissions.saveAndFlush(submission);
    }

    @Override
    public void saveMilestone(JpaMilestone milestone) {
        milestones.save(milestone);
    }
}
