package mtit.project.mini_upwork.controller.process.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.ResponseAPI;
import mtit.project.mini_upwork.common.web.response.ResponseMessage;
import mtit.project.mini_upwork.controller.dto.user.freelancer.FreelancerProfileRequest;
import mtit.project.mini_upwork.controller.dto.user.freelancer.FreelancerProfileResponse;
import mtit.project.mini_upwork.controller.dto.user.freelancer.UpdateFreelancerProfileRequest;
import mtit.project.mini_upwork.controller.mapper.user.FreelancerProfileControllerMapper;
import mtit.project.mini_upwork.helper.AuthHelper;
import mtit.project.mini_upwork.service.FreelancerProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/profiles/freelancer")
@RequiredArgsConstructor
public class FreelancerProfileController {

    private final FreelancerProfileService freelancerProfileService;
    private final FreelancerProfileControllerMapper freelancerProfileControllerMapper;
    private final AuthHelper authHelper;

    @PostMapping
    public ResponseEntity<ResponseAPI<FreelancerProfileResponse>> create(
            @Valid @RequestBody FreelancerProfileRequest request) {

        var userData = authHelper.getUser();
        var dto = freelancerProfileControllerMapper.toDto(request);
        dto.setUserId(userData.getId());

        var data = freelancerProfileService.create(dto);
        var result = freelancerProfileControllerMapper.toDomain(data);
        var response = ResponseAPI.<FreelancerProfileResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<ResponseAPI<FreelancerProfileResponse>> getMe() {

        var userData = authHelper.getUser();
        var data = freelancerProfileService.getMe(userData.getId());

        var result = freelancerProfileControllerMapper.toDomain(data);
        var response = ResponseAPI.<FreelancerProfileResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ResponseAPI<FreelancerProfileResponse>> getPublic(
            @PathVariable Long userId) {

        var data = freelancerProfileService.getPublic(userId);
        var result = freelancerProfileControllerMapper.toDomain(data);
        var response = ResponseAPI.<FreelancerProfileResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/me")
    public ResponseEntity<ResponseAPI<FreelancerProfileResponse>> updateMe(
            @Valid @RequestBody UpdateFreelancerProfileRequest request) {

        var userData = authHelper.getUser();
        var dto = freelancerProfileControllerMapper.toDto(request);
        dto.setUserId(userData.getId());

        var data = freelancerProfileService.update(dto);
        var result = freelancerProfileControllerMapper.toDomain(data);
        var response = ResponseAPI.<FreelancerProfileResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/me")
    public ResponseEntity<ResponseAPI<ResponseMessage>> deleteMe() {

        var userData = authHelper.getUser();
        freelancerProfileService.deleteMe(userData.getId());
        var response = ResponseAPI.<ResponseMessage>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(new ResponseMessage("Freelancer profile deleted"))
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}