package mtit.project.mini_upwork.controller.process.contract;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.*;
import mtit.project.mini_upwork.controller.dto.contract.*;
import mtit.project.mini_upwork.controller.dto.milestone.*;
import mtit.project.mini_upwork.helper.AuthHelper;
import mtit.project.mini_upwork.repository.model.enumeration.ContractStatus;
import mtit.project.mini_upwork.service.ContractService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import mtit.project.mini_upwork.repository.model.JpaMilestone;

@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor
public class ContractController {
    private final ContractService service;
    private final AuthHelper auth;

    private <T> ResponseEntity<ResponseAPI<T>> ok(T d) {
        return ResponseEntity.ok(ResponseAPI.<T>builder().code(ResponseCode.SUCCESS.getCode()).message(ResponseCode.SUCCESS.getMessage()).status(true).data(d).build());
    }

    @GetMapping("/contracts")
    public ResponseEntity<ResponseAPI<List<ContractResponse>>> list(Pageable p) {
        return ok(service.list(auth.getUser().getId(), p).map(this::contract).getContent());
    }

    @GetMapping("/contracts/{id}")
    public ResponseEntity<ResponseAPI<ContractResponse>> get(@PathVariable Long id) {
        return ok(contract(service.get(auth.getUser().getId(), id)));
    }

    @GetMapping("/contracts/{id}/timeline")
    public ResponseEntity<ResponseAPI<List<MilestoneResponse>>> timeline(@PathVariable Long id) {
        return ok(service.timeline(auth.getUser().getId(), id));
    }

    @PatchMapping("/contracts/{id}/activate")
    public ResponseEntity<ResponseAPI<ContractResponse>> activate(@PathVariable Long id) {
        return ok(contract(service.transition(auth.getUser().getId(), id, ContractStatus.ACTIVE)));
    }

    @PatchMapping("/contracts/{id}/complete")
    public ResponseEntity<ResponseAPI<ContractResponse>> complete(@PathVariable Long id) {
        return ok(contract(service.transition(auth.getUser().getId(), id, ContractStatus.COMPLETED)));
    }

    @PatchMapping("/contracts/{id}/cancel")
    public ResponseEntity<ResponseAPI<ContractResponse>> cancel(@PathVariable Long id) {
        return ok(contract(service.transition(auth.getUser().getId(), id, ContractStatus.CANCELLED)));
    }

    @PostMapping("/contracts/{id}/milestones")
    public ResponseEntity<ResponseAPI<MilestoneResponse>> create(@PathVariable Long id, @Valid @RequestBody CreateMilestoneRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ok(milestone(service.createMilestone(auth.getUser().getId(), id, r))).getBody());
    }

    @GetMapping("/contracts/{id}/milestones")
    public ResponseEntity<ResponseAPI<List<MilestoneResponse>>> milestones(@PathVariable Long id) {
        return ok(service.milestones(auth.getUser().getId(), id));
    }

    @GetMapping("/milestones/{id}")
    public ResponseEntity<ResponseAPI<MilestoneResponse>> getMilestone(@PathVariable Long id) {
        return ok(service.getMilestone(auth.getUser().getId(), id));
    }

    @PutMapping("/milestones/{id}")
    public ResponseEntity<ResponseAPI<MilestoneResponse>> update(@PathVariable Long id, @Valid @RequestBody UpdateMilestoneRequest r) {
        return ok(milestone(service.updateMilestone(auth.getUser().getId(), id, r)));
    }

    @PatchMapping("/milestones/{id}/cancel")
    public ResponseEntity<ResponseAPI<MilestoneResponse>> cancelMilestone(@PathVariable Long id) {
        return ok(milestone(service.cancelMilestone(auth.getUser().getId(), id)));
    }

    private ContractResponse contract(mtit.project.mini_upwork.repository.model.JpaContract c) {
        return ContractResponse.builder().id(c.getId()).proposalId(c.getProposalId()).jobId(c.getJobId()).clientUserId(c.getClientUserId()).freelancerUserId(c.getFreelancerUserId()).title(c.getTitle()).terms(c.getTerms()).totalAmount(c.getTotalAmount()).currencyCode(c.getCurrencyCode()).status(c.getStatus()).startAt(c.getStartAt()).endAt(c.getEndAt()).createdAt(c.getCreatedAt()).updatedAt(c.getUpdatedAt()).build();
    }

    private MilestoneResponse milestone(JpaMilestone m) {
        return MilestoneResponse.builder().id(m.getId()).contractId(m.getContractId()).sequenceNo(m.getSequenceNo()).title(m.getTitle()).description(m.getDescription()).amount(m.getAmount()).dueAt(m.getDueAt()).status(m.getStatus()).submittedAt(m.getSubmittedAt()).completedAt(m.getCompletedAt()).createdAt(m.getCreatedAt()).updatedAt(m.getUpdatedAt()).build();
    }
}
