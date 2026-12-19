package mtit.project.mini_upwork.service;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.controller.dto.milestone.*;
import mtit.project.mini_upwork.exception.*;
import mtit.project.mini_upwork.repository.*;
import mtit.project.mini_upwork.repository.model.*;
import mtit.project.mini_upwork.repository.model.enumeration.*;
import mtit.project.mini_upwork.service.mapper.contract.ContractMapper;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ContractService {
    private final JpaContractRepository contracts;
    private final JpaMilestoneRepository milestones;
    private final IEligibilityRoleValidator roles;
    private final ContractMapper mapper;
    private final JpaSubmissionRepository submissions;

    @Transactional(readOnly = true)
    public Page<JpaContract> list(Long u, Pageable p) {
        roles.validate(u, Permission.CONTRACT_VIEW);
        return contracts.findByClientUserIdOrFreelancerUserId(u, u, p);
    }

    @Transactional(readOnly = true)
    public JpaContract get(Long u, Long id) {
        roles.validate(u, Permission.CONTRACT_VIEW);
        return contracts.findByIdAndClientUserId(id, u).or(() -> contracts.findByIdAndFreelancerUserId(id, u)).orElseThrow(() -> new ResourceNotFound("Contract not found"));
    }

    @Transactional
    public JpaContract transition(Long u, Long id, ContractStatus target) {
        var c = lockContract(u, id);
        if (target == ContractStatus.ACTIVE) {
            roles.validate(u, Permission.CONTRACT_ACCEPT);
            if (!c.getStatus().equals("PENDING"))
                throw new ValidationFailedException("Only PENDING contract can activate");
            c.setStatus("ACTIVE");
            c.setStartAt(java.time.LocalDateTime.now());
        } else if (target == ContractStatus.COMPLETED) {
            if (!c.getStatus().equals("ACTIVE"))
                throw new ValidationFailedException("Only ACTIVE contract can complete");
            var activeMilestones = milestones.findByContractIdOrderBySequenceNo(id).stream()
                    .filter(m -> m.getStatus() != MilestoneStatus.CANCELLED).toList();
            if (!c.getClientUserId().equals(u) || activeMilestones.isEmpty()
                    || activeMilestones.stream().anyMatch(m -> m.getStatus() != MilestoneStatus.COMPLETED))
                throw new ValidationFailedException("Only client can complete a contract with all milestones completed");
            c.setStatus("COMPLETED");
            c.setEndAt(java.time.LocalDateTime.now());
        } else {
            roles.validate(u, Permission.CONTRACT_TERMINATE);
            if (c.getStatus().equals("COMPLETED"))
                throw new ValidationFailedException("Completed contract cannot be cancelled");
            c.setStatus("CANCELLED");
            c.setEndAt(java.time.LocalDateTime.now());
        }
        return contracts.save(c);
    }

    @Transactional(readOnly = true)
    public List<MilestoneResponse> timeline(Long u, Long id) {
        return mapper.toMilestoneResponses(milestones.findByContractIdOrderBySequenceNo(get(u, id).getId()));
    }

    @Transactional
    public JpaMilestone createMilestone(Long u, Long cid, CreateMilestoneRequest r) {
        roles.validate(u, Permission.MILESTONE_CREATE);
        var c = lockContract(u, cid);
        if (!c.getClientUserId().equals(u) || !c.getStatus().equals("ACTIVE") && !c.getStatus().equals("PENDING"))
            throw new RoleInsufficientException("Only client can add milestone");
        if (milestones.existsByContractIdAndSequenceNo(cid, r.getSequenceNo()))
            throw new DuplicateDataException("sequenceNo already exists");
        var sum = milestones.sumActiveAmount(cid, MilestoneStatus.CANCELLED).add(r.getAmount());
        if (sum.compareTo(c.getTotalAmount()) > 0)
            throw new ValidationFailedException("Milestones exceed contract total");
        return milestones.save(JpaMilestone.builder().contractId(cid).sequenceNo(r.getSequenceNo()).title(r.getTitle()).description(r.getDescription()).amount(r.getAmount()).dueAt(r.getDueAt()).build());
    }

    @Transactional(readOnly = true)
    public List<MilestoneResponse> milestones(Long u, Long cid) {
        return mapper.toMilestoneResponses(milestones.findByContractIdOrderBySequenceNo(get(u, cid).getId()));
    }

    @Transactional(readOnly = true)
    public MilestoneResponse getMilestone(Long userId, Long milestoneId) {
        var milestone = milestones.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFound("Milestone not found: " + milestoneId));
        get(userId, milestone.getContractId());
        return mapper.toResponse(milestone);
    }

    @Transactional
    public JpaMilestone updateMilestone(Long u, Long id, UpdateMilestoneRequest r) {
        roles.validate(u, Permission.MILESTONE_UPDATE);
        var c = lockContract(u, milestones.findContractIdById(id)
                .orElseThrow(() -> new ResourceNotFound("Milestone not found")));
        var m = milestones.findById(id).orElseThrow(() -> new ResourceNotFound("Milestone not found"));
        requireMutableContract(c);
        if (!c.getClientUserId().equals(u) || m.getStatus() != MilestoneStatus.PENDING)
            throw new ValidationFailedException("Only pending milestone can be updated");
        if (submissions.existsByMilestoneId(id))
            throw new ValidationFailedException("Milestone with submissions cannot be changed");
        var sum = milestones.sumActiveAmount(c.getId(), MilestoneStatus.CANCELLED).subtract(m.getAmount()).add(r.getAmount());
        if (sum.compareTo(c.getTotalAmount()) > 0)
            throw new ValidationFailedException("Milestones exceed contract total");
        m.setTitle(r.getTitle());
        m.setDescription(r.getDescription());
        m.setAmount(r.getAmount());
        m.setDueAt(r.getDueAt());
        return milestones.save(m);
    }

    @Transactional
    public JpaMilestone cancelMilestone(Long u, Long id) {
        roles.validate(u, Permission.MILESTONE_DELETE);
        var c = lockContract(u, milestones.findContractIdById(id)
                .orElseThrow(() -> new ResourceNotFound("Milestone not found")));
        var m = milestones.findById(id).orElseThrow(() -> new ResourceNotFound("Milestone not found"));
        requireMutableContract(c);
        if (!c.getClientUserId().equals(u) || m.getStatus() == MilestoneStatus.COMPLETED)
            throw new ValidationFailedException("Milestone cannot be cancelled");
        if (submissions.existsByMilestoneId(id))
            throw new ValidationFailedException("Milestone with submissions cannot be cancelled");
        m.setStatus(MilestoneStatus.CANCELLED);
        return milestones.save(m);
    }

    private JpaContract lockContract(Long userId, Long id) {
        roles.validate(userId, Permission.CONTRACT_VIEW);
        var contract = contracts.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFound("Contract not found"));
        if (!contract.getClientUserId().equals(userId) && !contract.getFreelancerUserId().equals(userId)) {
            throw new RoleInsufficientException("Only contract parties can access contract");
        }
        return contract;
    }

    private void requireMutableContract(JpaContract contract) {
        if (!"PENDING".equals(contract.getStatus()) && !"ACTIVE".equals(contract.getStatus())) {
            throw new ValidationFailedException("Contract cannot be changed in its current status");
        }
    }
}
