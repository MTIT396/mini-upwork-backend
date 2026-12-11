package mtit.project.mini_upwork.controller.process.job;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.PageableObject;
import mtit.project.mini_upwork.common.web.response.ResponseAPI;
import mtit.project.mini_upwork.common.web.response.ResponseMessage;
import mtit.project.mini_upwork.controller.dto.job.CreateJobRequest;
import mtit.project.mini_upwork.controller.dto.job.JobResponse;
import mtit.project.mini_upwork.controller.dto.job.UpdateJobRequest;
import mtit.project.mini_upwork.controller.mapper.job.JobControllerMapper;
import mtit.project.mini_upwork.helper.AuthHelper;
import mtit.project.mini_upwork.repository.model.enumeration.BudgetType;
import mtit.project.mini_upwork.repository.model.enumeration.JobStatus;
import mtit.project.mini_upwork.service.JobService;
import mtit.project.mini_upwork.service.dto.job.JobSearchCriteria;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("api/v1/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final JobControllerMapper jobControllerMapper;
    private final AuthHelper authHelper;

    // ==================== SEARCH (PUBLIC) ====================
    @GetMapping
    public ResponseEntity<ResponseAPI<PageableObject<List<JobResponse>>>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) List<Long> skillIds,
            @RequestParam(required = false) BudgetType budgetType,
            @RequestParam(required = false) BigDecimal minBudget,
            @RequestParam(required = false) BigDecimal maxBudget,
            @RequestParam(required = false) String currencyCode,
            @RequestParam(required = false) JobStatus status,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        var criteria = JobSearchCriteria.builder()
                .keyword(keyword)
                .categoryId(categoryId)
                .skillIds(skillIds)
                .budgetType(budgetType)
                .minBudget(minBudget)
                .maxBudget(maxBudget)
                .currencyCode(currencyCode)
                .status(status)
                .build();

        var data = jobService.search(criteria, pageable);
        var result = PageableObject.<List<JobResponse>>builder()
                .content(jobControllerMapper.toDomainList(data.getContent()))
                .totalElements(data.getTotalElements())
                .totalPage(data.getTotalPage())
                .currentPage(data.getCurrentPage())
                .build();
        return ok(result);
    }

    // ==================== MY JOBS ====================
    @GetMapping("/my")
    public ResponseEntity<ResponseAPI<PageableObject<List<JobResponse>>>> getMyJobs(
            @RequestParam(required = false) JobStatus status,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        var userData = authHelper.getUser();
        var criteria = JobSearchCriteria.builder().status(status).build();
        var data = jobService.getMyJobs(userData.getId(), criteria, pageable);
        var result = PageableObject.<List<JobResponse>>builder()
                .content(jobControllerMapper.toDomainList(data.getContent()))
                .totalElements(data.getTotalElements())
                .totalPage(data.getTotalPage())
                .currentPage(data.getCurrentPage())
                .build();
        return ok(result);
    }

    // ==================== DETAIL ====================
    @GetMapping("/{id}")
    public ResponseEntity<ResponseAPI<JobResponse>> getById(@PathVariable Long id) {
        Long currentUserId = null;
        try {
            currentUserId = authHelper.getUser().getId();
        } catch (Exception ignored) {
            // public access
        }
        var data = jobService.getById(id, currentUserId);
        return ok(jobControllerMapper.toDomain(data));
    }

    // ==================== CREATE ====================
    @PostMapping
    public ResponseEntity<ResponseAPI<JobResponse>> create(
            @Valid @RequestBody CreateJobRequest request) {
        var userData = authHelper.getUser();
        var dto = jobControllerMapper.toDto(request);
        var data = jobService.create(userData.getId(), dto);
        var response = ResponseAPI.<JobResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(jobControllerMapper.toDomain(data))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ==================== UPDATE ====================
    @PutMapping("/{id}")
    public ResponseEntity<ResponseAPI<JobResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateJobRequest request) {
        var userData = authHelper.getUser();
        var dto = jobControllerMapper.toDto(request);
        var data = jobService.update(userData.getId(), id, dto);
        return ok(jobControllerMapper.toDomain(data));
    }

    // ==================== LIFECYCLE ====================
    @PatchMapping("/{id}/publish")
    public ResponseEntity<ResponseAPI<JobResponse>> publish(@PathVariable Long id) {
        var userData = authHelper.getUser();
        var data = jobService.publish(userData.getId(), id);
        return ok(jobControllerMapper.toDomain(data));
    }

    @PatchMapping("/{id}/close")
    public ResponseEntity<ResponseAPI<JobResponse>> close(@PathVariable Long id) {
        var userData = authHelper.getUser();
        var data = jobService.close(userData.getId(), id);
        return ok(jobControllerMapper.toDomain(data));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ResponseAPI<JobResponse>> cancel(@PathVariable Long id) {
        var userData = authHelper.getUser();
        var data = jobService.cancel(userData.getId(), id);
        return ok(jobControllerMapper.toDomain(data));
    }

    @PatchMapping("/{id}/reopen")
    public ResponseEntity<ResponseAPI<JobResponse>> reopen(@PathVariable Long id) {
        var userData = authHelper.getUser();
        var data = jobService.reopen(userData.getId(), id);
        return ok(jobControllerMapper.toDomain(data));
    }

    @PatchMapping("/{id}/start")
    public ResponseEntity<ResponseAPI<JobResponse>> start(@PathVariable Long id) {
        var userData = authHelper.getUser();
        var data = jobService.start(userData.getId(), id);
        return ok(jobControllerMapper.toDomain(data));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<ResponseAPI<JobResponse>> complete(@PathVariable Long id) {
        var userData = authHelper.getUser();
        var data = jobService.complete(userData.getId(), id);
        return ok(jobControllerMapper.toDomain(data));
    }

    // ==================== DELETE ====================
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseAPI<ResponseMessage>> delete(@PathVariable Long id) {
        var userData = authHelper.getUser();
        jobService.delete(userData.getId(), id);
        var response = ResponseAPI.<ResponseMessage>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(new ResponseMessage("Job deleted"))
                .build();
        return ResponseEntity.ok(response);
    }

    // ==================== helpers ====================
    private ResponseEntity<ResponseAPI<PageableObject<List<JobResponse>>>> ok(
            PageableObject<List<JobResponse>> data) {
        return ResponseEntity.ok(ResponseAPI.<PageableObject<List<JobResponse>>>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(data)
                .build());
    }

    private ResponseEntity<ResponseAPI<JobResponse>> ok(JobResponse data) {
        return ResponseEntity.ok(ResponseAPI.<JobResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(data)
                .build());
    }
}