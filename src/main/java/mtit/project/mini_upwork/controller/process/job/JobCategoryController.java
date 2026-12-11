package mtit.project.mini_upwork.controller.process.job;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.ResponseAPI;
import mtit.project.mini_upwork.controller.dto.job.CreateJobCategoryRequest;
import mtit.project.mini_upwork.controller.dto.job.JobCategoryResponse;
import mtit.project.mini_upwork.controller.dto.job.UpdateJobCategoryRequest;
import mtit.project.mini_upwork.controller.dto.job.UpdateJobCategoryStatusRequest;
import mtit.project.mini_upwork.controller.mapper.job.JobCategoryControllerMapper;
import mtit.project.mini_upwork.helper.AuthHelper;
import mtit.project.mini_upwork.service.JobCategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/job-categories")
@RequiredArgsConstructor
public class JobCategoryController {

    private final JobCategoryService jobCategoryService;
    private final JobCategoryControllerMapper jobCategoryControllerMapper;
    private final AuthHelper authHelper;

    @GetMapping
    public ResponseEntity<ResponseAPI<List<JobCategoryResponse>>> getAll() {
        var data = jobCategoryService.getAllActive();
        return ok(jobCategoryControllerMapper.toDomainList(data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseAPI<JobCategoryResponse>> getById(@PathVariable Long id) {
        var data = jobCategoryService.getById(id);
        return ok(jobCategoryControllerMapper.toDomain(data));
    }

    @PostMapping
    public ResponseEntity<ResponseAPI<JobCategoryResponse>> create(
            @Valid @RequestBody CreateJobCategoryRequest request) {
        var userData = authHelper.getUser();
        var dto = jobCategoryControllerMapper.toDto(request);
        var data = jobCategoryService.create(userData.getId(), dto);
        var response = ResponseAPI.<JobCategoryResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(jobCategoryControllerMapper.toDomain(data))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseAPI<JobCategoryResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateJobCategoryRequest request) {
        var userData = authHelper.getUser();
        var dto = jobCategoryControllerMapper.toDto(request);
        var data = jobCategoryService.update(userData.getId(), id, dto);
        return ok(jobCategoryControllerMapper.toDomain(data));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ResponseAPI<JobCategoryResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateJobCategoryStatusRequest request) {
        var userData = authHelper.getUser();
        var data = jobCategoryService.updateStatus(userData.getId(), id, request.getIsActive());
        return ok(jobCategoryControllerMapper.toDomain(data));
    }

    private ResponseEntity<ResponseAPI<List<JobCategoryResponse>>> ok(List<JobCategoryResponse> data) {
        return ResponseEntity.ok(ResponseAPI.<List<JobCategoryResponse>>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(data)
                .build());
    }

    private ResponseEntity<ResponseAPI<JobCategoryResponse>> ok(JobCategoryResponse data) {
        return ResponseEntity.ok(ResponseAPI.<JobCategoryResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(data)
                .build());
    }
}