package mtit.project.mini_upwork.controller.process.skill;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.ResponseAPI;
import mtit.project.mini_upwork.controller.dto.skill.CreateSkillRequest;
import mtit.project.mini_upwork.controller.dto.skill.SkillResponse;
import mtit.project.mini_upwork.controller.dto.skill.UpdateSkillRequest;
import mtit.project.mini_upwork.controller.dto.skill.UpdateSkillStatusRequest;
import mtit.project.mini_upwork.controller.mapper.skill.SkillControllerMapper;
import mtit.project.mini_upwork.helper.AuthHelper;
import mtit.project.mini_upwork.service.SkillService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;
    private final SkillControllerMapper skillControllerMapper;
    private final AuthHelper authHelper;

    @GetMapping
    public ResponseEntity<ResponseAPI<List<SkillResponse>>> getAll() {
        var data = skillService.getAllActive();
        var result = skillControllerMapper.toDomainList(data);
        return ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseAPI<SkillResponse>> getById(@PathVariable Long id) {
        var data = skillService.getById(id);
        return ok(skillControllerMapper.toDomain(data));
    }

    @PostMapping
    public ResponseEntity<ResponseAPI<SkillResponse>> create(
            @Valid @RequestBody CreateSkillRequest request) {
        var userData = authHelper.getUser();
        var dto = skillControllerMapper.toDto(request);
        var data = skillService.create(userData.getId(), dto);
        var response = ResponseAPI.<SkillResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(skillControllerMapper.toDomain(data))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseAPI<SkillResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSkillRequest request) {
        var userData = authHelper.getUser();
        var dto = skillControllerMapper.toDto(request);
        var data = skillService.update(userData.getId(), id, dto);
        return ok(skillControllerMapper.toDomain(data));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ResponseAPI<SkillResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSkillStatusRequest request) {
        var userData = authHelper.getUser();
        var data = skillService.updateStatus(userData.getId(), id, request.getIsActive());
        return ok(skillControllerMapper.toDomain(data));
    }

    private ResponseEntity<ResponseAPI<List<SkillResponse>>> ok(List<SkillResponse> data) {
        return ResponseEntity.ok(ResponseAPI.<List<SkillResponse>>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(data)
                .build());
    }

    private ResponseEntity<ResponseAPI<SkillResponse>> ok(SkillResponse data) {
        return ResponseEntity.ok(ResponseAPI.<SkillResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(data)
                .build());
    }
}