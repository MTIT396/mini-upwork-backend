package mtit.project.mini_upwork.controller.process.submission;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.*;
import mtit.project.mini_upwork.controller.dto.submission.*;
import mtit.project.mini_upwork.controller.mapper.submission.SubmissionControllerMapper;
import mtit.project.mini_upwork.helper.AuthHelper;
import mtit.project.mini_upwork.service.SubmissionService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor
public class SubmissionController {
    private final SubmissionService service;
    private final SubmissionControllerMapper mapper;
    private final AuthHelper authHelper;

    @PostMapping("/milestones/{milestoneId}/submissions")
    public ResponseEntity<ResponseAPI<SubmissionResponse>> create(
            @PathVariable Long milestoneId, @Valid @RequestBody CreateSubmissionRequest request) {
        var data = mapper.toDomain(service.create(authHelper.getUser().getId(), milestoneId, mapper.toDto(request)));
        return ResponseEntity.status(HttpStatus.CREATED).body(response(data));
    }

    @GetMapping("/milestones/{milestoneId}/submissions")
    public ResponseEntity<ResponseAPI<PageableObject<List<SubmissionResponse>>>> history(
            @PathVariable Long milestoneId, Pageable pageable) {
        var page = service.history(authHelper.getUser().getId(), milestoneId, pageable);
        var data = PageableObject.<List<SubmissionResponse>>builder().content(mapper.toDomainList(page.getContent()))
                .currentPage(page.getCurrentPage()).totalPage(page.getTotalPage()).totalElements(page.getTotalElements()).build();
        return ResponseEntity.ok(response(data));
    }

    @GetMapping("/submissions/{id}")
    public ResponseEntity<ResponseAPI<SubmissionResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(response(mapper.toDomain(service.getById(authHelper.getUser().getId(), id))));
    }

    @PatchMapping("/submissions/{id}/approve")
    public ResponseEntity<ResponseAPI<SubmissionResponse>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(response(mapper.toDomain(service.approve(authHelper.getUser().getId(), id))));
    }

    @PatchMapping("/submissions/{id}/request-revision")
    public ResponseEntity<ResponseAPI<SubmissionResponse>> requestRevision(
            @PathVariable Long id, @Valid @RequestBody RequestRevisionRequest request) {
        var data = mapper.toDomain(service.requestRevision(authHelper.getUser().getId(), id, mapper.toDto(request)));
        return ResponseEntity.ok(response(data));
    }

    private <T> ResponseAPI<T> response(T data) {
        return ResponseAPI.<T>builder().code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage()).status(true).data(data).build();
    }
}
