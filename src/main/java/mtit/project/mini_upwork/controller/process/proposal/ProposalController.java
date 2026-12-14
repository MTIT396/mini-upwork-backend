package mtit.project.mini_upwork.controller.process.proposal;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.*;
import mtit.project.mini_upwork.controller.dto.proposal.*;
import mtit.project.mini_upwork.helper.AuthHelper;
import mtit.project.mini_upwork.service.ProposalService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor
public class ProposalController {
    private final ProposalService service;
    private final AuthHelper auth;

    @PostMapping("/jobs/{jobId}/proposals")
    public ResponseEntity<ResponseAPI<ProposalResponse>> create(
            @PathVariable Long jobId, @Valid @RequestBody CreateProposalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ok(service.create(auth.getUser().getId(), jobId, request)).getBody());
    }

    @GetMapping("/jobs/{jobId}/proposals")
    public ResponseEntity<ResponseAPI<PageableObject<List<ProposalResponse>>>> byJob(
            @PathVariable Long jobId, Pageable pageable) {
        return ok(service.byJob(auth.getUser().getId(), jobId, pageable));
    }

    @GetMapping("/proposals/my")
    public ResponseEntity<ResponseAPI<PageableObject<List<ProposalResponse>>>> mine(Pageable pageable) {
        return ok(service.mine(auth.getUser().getId(), pageable));
    }

    @GetMapping("/proposals/{id}")
    public ResponseEntity<ResponseAPI<ProposalResponse>> get(@PathVariable Long id) {
        return ok(service.get(auth.getUser().getId(), id));
    }

    @PatchMapping("/proposals/{id}/withdraw")
    public ResponseEntity<ResponseAPI<ProposalResponse>> withdraw(@PathVariable Long id) {
        return ok(service.withdraw(auth.getUser().getId(), id));
    }

    @PatchMapping("/proposals/{id}/accept")
    public ResponseEntity<ResponseAPI<ProposalResponse>> accept(@PathVariable Long id) {
        return ok(service.decide(auth.getUser().getId(), id, true));
    }

    @PatchMapping("/proposals/{id}/reject")
    public ResponseEntity<ResponseAPI<ProposalResponse>> reject(@PathVariable Long id) {
        return ok(service.decide(auth.getUser().getId(), id, false));
    }

    private <T> ResponseEntity<ResponseAPI<T>> ok(T data) {
        return ResponseEntity.ok(ResponseAPI.<T>builder()
                .code(ResponseCode.SUCCESS.getCode()).message(ResponseCode.SUCCESS.getMessage())
                .status(true).data(data).build());
    }
}
