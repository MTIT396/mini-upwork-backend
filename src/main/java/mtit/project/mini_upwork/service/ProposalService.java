package mtit.project.mini_upwork.service;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.response.PageableObject;
import mtit.project.mini_upwork.controller.dto.proposal.*;
import mtit.project.mini_upwork.exception.*;
import mtit.project.mini_upwork.repository.*;
import mtit.project.mini_upwork.repository.model.*;
import mtit.project.mini_upwork.repository.model.enumeration.*;
import mtit.project.mini_upwork.service.provider.IFreelancerProfileProvider;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ProposalService {
    private final JpaProposalRepository proposals;
    private final JpaContractRepository contracts;
    private final JpaJobRepository jobs;
    private final IFreelancerProfileProvider freelancerProfiles;
    private final IEligibilityRoleValidator roles;

    @Transactional
    public ProposalResponse create(Long userId, Long jobId, CreateProposalRequest request) {
        roles.validate(userId, Permission.PROPOSAL_CREATE);
        if (!freelancerProfiles.existsByUserId(userId)) {
            throw new ResourceNotFound("Freelancer profile not found. Create profile first.");
        }
        var job = lockJob(jobId);
        if (job.getClientUserId().equals(userId)) {
            throw new ValidationFailedException("Cannot apply to your own job");
        }
        requireOpen(job);
        if (proposals.existsByJobIdAndFreelancerUserId(jobId, userId)) {
            throw new DuplicateDataException("Only one proposal per freelancer per job is allowed");
        }
        try {
            Currency.getInstance(request.getCurrencyCode());
        } catch (IllegalArgumentException e) {
            throw new ValidationFailedException("currencyCode must be a valid ISO 4217 code");
        }
        var proposal = JpaProposal.builder()
                .jobId(jobId).freelancerUserId(userId)
                .coverLetter(request.getCoverLetter()).proposedAmount(request.getProposedAmount())
                .currencyCode(request.getCurrencyCode())
                .proposedDurationDays(request.getProposedDurationDays()).build();
        return out(proposals.saveAndFlush(proposal));
    }

    @Transactional(readOnly = true)
    public PageableObject<List<ProposalResponse>> byJob(Long userId, Long jobId, Pageable pageable) {
        roles.validate(userId, Permission.PROPOSAL_VIEW);
        requireOwner(job(jobId), userId);
        return page(proposals.findByJobId(jobId, safePage(pageable)));
    }

    @Transactional(readOnly = true)
    public PageableObject<List<ProposalResponse>> mine(Long userId, Pageable pageable) {
        roles.validate(userId, Permission.PROPOSAL_CREATE);
        return page(proposals.findByFreelancerUserId(userId, safePage(pageable)));
    }

    @Transactional(readOnly = true)
    public ProposalResponse get(Long userId, Long id) {
        roles.validate(userId, Permission.PROPOSAL_VIEW);
        var proposal = proposal(id);
        if (!proposal.getFreelancerUserId().equals(userId)
                && !job(proposal.getJobId()).getClientUserId().equals(userId)) {
            throw new RoleInsufficientException("Only applicant or job owner can view proposal");
        }
        return out(proposal);
    }

    @Transactional
    public ProposalResponse withdraw(Long userId, Long id) {
        roles.validate(userId, Permission.PROPOSAL_WITHDRAW);
        lockJob(proposalJobId(id));
        var proposal = proposal(id);
        if (!proposal.getFreelancerUserId().equals(userId)) {
            throw new RoleInsufficientException("Only applicant can withdraw proposal");
        }
        requireSubmitted(proposal);
        proposal.setStatus(ProposalStatus.WITHDRAWN);
        return out(proposals.saveAndFlush(proposal));
    }

    @Transactional
    public ProposalResponse decide(Long userId, Long id, boolean accept) {
        roles.validate(userId, accept ? Permission.PROPOSAL_ACCEPT : Permission.PROPOSAL_REJECT);
        // Every mutation locks the job before loading proposal state.
        var job = lockJob(proposalJobId(id));
        var proposal = proposal(id);
        requireOwner(job, userId);
        if (proposal.getFreelancerUserId().equals(userId)) {
            throw new RoleInsufficientException("Cannot decide your own proposal");
        }
        requireSubmitted(proposal);
        if (accept) {
            requireOpen(job);
            if (contracts.existsByJobId(job.getId())) {
                throw new DuplicateDataException("Job already has a contract");
            }
            proposals.findByJobIdAndStatus(job.getId(), ProposalStatus.SUBMITTED)
                    .stream().filter(other -> !other.getId().equals(id))
                    .forEach(other -> other.setStatus(ProposalStatus.REJECTED));
            proposal.setStatus(ProposalStatus.ACCEPTED);
            contracts.save(JpaContract.builder()
                    .jobId(job.getId()).proposalId(id).clientUserId(userId)
                    .freelancerUserId(proposal.getFreelancerUserId())
                    .title(job.getTitle()).totalAmount(proposal.getProposedAmount()).currencyCode(proposal.getCurrencyCode())
                    .build());
            job.setStatus(JobStatus.IN_PROGRESS);
        } else {
            proposal.setStatus(ProposalStatus.REJECTED);
        }
        return out(proposals.saveAndFlush(proposal));
    }

    private Long proposalJobId(Long id) {
        return proposals.findJobIdById(id)
                .orElseThrow(() -> new ResourceNotFound("Proposal not found: " + id));
    }

    private JpaProposal proposal(Long id) {
        return proposals.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Proposal not found: " + id));
    }

    private JpaJob job(Long id) {
        return jobs.findById(id).orElseThrow(() -> new ResourceNotFound("Job not found: " + id));
    }

    private JpaJob lockJob(Long id) {
        return jobs.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFound("Job not found: " + id));
    }

    private void requireOwner(JpaJob job, Long userId) {
        if (!job.getClientUserId().equals(userId)) {
            throw new RoleInsufficientException("Only job owner can manage proposals");
        }
    }

    private void requireOpen(JpaJob job) {
        if (job.getStatus() != JobStatus.OPEN) {
            throw new ValidationFailedException("Job must be OPEN");
        }
    }

    private void requireSubmitted(JpaProposal proposal) {
        if (proposal.getStatus() != ProposalStatus.SUBMITTED) {
            throw new ValidationFailedException("Only SUBMITTED proposal can transition");
        }
    }

    private Pageable safePage(Pageable pageable) {
        var fields = Set.of("id", "createdAt", "updatedAt", "proposedAmount", "status");
        for (var order : pageable.getSort()) {
            if (!fields.contains(order.getProperty())) {
                throw new ValidationFailedException("Unsupported proposal sort: " + order.getProperty());
            }
        }
        var sort = pageable.getSort().isSorted() ? pageable.getSort()
                : Sort.by(Sort.Direction.DESC, "createdAt");
        return PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 100),
                sort.and(Sort.by(Sort.Direction.DESC, "id")));
    }

    private PageableObject<List<ProposalResponse>> page(Page<JpaProposal> page) {
        return PageableObject.<List<ProposalResponse>>builder()
                .content(page.getContent().stream().map(this::out).toList())
                .totalElements(page.getTotalElements()).totalPage(page.getTotalPages())
                .currentPage(page.getNumber()).build();
    }

    private ProposalResponse out(JpaProposal p) {
        return ProposalResponse.builder().id(p.getId()).jobId(p.getJobId())
                .freelancerUserId(p.getFreelancerUserId()).coverLetter(p.getCoverLetter())
                .proposedAmount(p.getProposedAmount()).currencyCode(p.getCurrencyCode())
                .proposedDurationDays(p.getProposedDurationDays()).status(p.getStatus().name())
                .createdAt(p.getCreatedAt()).updatedAt(p.getUpdatedAt()).build();
    }
}

