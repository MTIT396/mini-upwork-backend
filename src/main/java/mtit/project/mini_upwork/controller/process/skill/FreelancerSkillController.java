package mtit.project.mini_upwork.controller.process.skill;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.ResponseAPI;
import mtit.project.mini_upwork.common.web.response.ResponseMessage;
import mtit.project.mini_upwork.controller.dto.skill.AddFreelancerSkillRequest;
import mtit.project.mini_upwork.controller.dto.skill.FreelancerSkillResponse;
import mtit.project.mini_upwork.controller.mapper.skill.FreelancerSkillControllerMapper;
import mtit.project.mini_upwork.helper.AuthHelper;
import mtit.project.mini_upwork.service.FreelancerSkillService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/profiles/freelancer/me/skills")
@RequiredArgsConstructor
public class FreelancerSkillController {

    private final FreelancerSkillService freelancerSkillService;
    private final FreelancerSkillControllerMapper freelancerSkillControllerMapper;
    private final AuthHelper authHelper;

    @GetMapping
    public ResponseEntity<ResponseAPI<List<FreelancerSkillResponse>>> getMySkills() {

        var userData = authHelper.getUser();
        var data = freelancerSkillService.getMySkills(userData.getId());
        var result = freelancerSkillControllerMapper.toDomainList(data);
        var response = ResponseAPI.<List<FreelancerSkillResponse>>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ResponseAPI<FreelancerSkillResponse>> addSkill(
            @Valid @RequestBody AddFreelancerSkillRequest request) {

        var userData = authHelper.getUser();
        var dto = freelancerSkillControllerMapper.toDto(request);
        var data = freelancerSkillService.addSkill(userData.getId(), dto);
        var result = freelancerSkillControllerMapper.toDomain(data);
        var response = ResponseAPI.<FreelancerSkillResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping
    public ResponseEntity<ResponseAPI<List<FreelancerSkillResponse>>> replaceSkills(
            @Valid @RequestBody List<AddFreelancerSkillRequest> requests) {

        var userData = authHelper.getUser();
        var dtos = requests.stream()
                .map(freelancerSkillControllerMapper::toDto)
                .toList();
        var data = freelancerSkillService.replaceSkills(userData.getId(), dtos);
        var result = freelancerSkillControllerMapper.toDomainList(data);
        var response = ResponseAPI.<List<FreelancerSkillResponse>>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{skillId}")
    public ResponseEntity<ResponseAPI<ResponseMessage>> removeSkill(
            @PathVariable Long skillId) {

        var userData = authHelper.getUser();
        freelancerSkillService.removeSkill(userData.getId(), skillId);
        var response = ResponseAPI.<ResponseMessage>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(new ResponseMessage("Skill removed from profile"))
                .build();
        return ResponseEntity.ok(response);
    }
}