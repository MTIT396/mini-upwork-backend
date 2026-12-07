package mtit.project.mini_upwork.controller.process.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.ResponseAPI;
import mtit.project.mini_upwork.common.web.response.ResponseMessage;
import mtit.project.mini_upwork.controller.dto.user.ClientProfileRequest;
import mtit.project.mini_upwork.controller.dto.user.ClientProfileResponse;
import mtit.project.mini_upwork.controller.dto.user.UpdateClientProfileRequest;
import mtit.project.mini_upwork.controller.mapper.user.ClientProfileControllerMapper;
import mtit.project.mini_upwork.helper.AuthHelper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import mtit.project.mini_upwork.service.ClientProfileService;

@RestController
@RequestMapping("api/v1/profiles/client")
@RequiredArgsConstructor
public class ClientProfileController {

    private final ClientProfileService clientProfileService;
    private final ClientProfileControllerMapper clientProfileControllerMapper;
    private final AuthHelper authHelper;

    @PostMapping
    public ResponseEntity<ResponseAPI<ClientProfileResponse>> create(
            @Valid @RequestBody ClientProfileRequest request) {

        var userData = authHelper.getUser();
        var dto = clientProfileControllerMapper.toDto(request);
        dto.setUserId(userData.getId());

        var data = clientProfileService.create(dto);
        var result = clientProfileControllerMapper.toDomain(data);
        var response = ResponseAPI.<ClientProfileResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<ResponseAPI<ClientProfileResponse>> getMe() {

        var userData = authHelper.getUser();
        var data = clientProfileService.getMe(userData.getId());

        var result = clientProfileControllerMapper.toDomain(data);
        var response = ResponseAPI.<ClientProfileResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ResponseAPI<ClientProfileResponse>> getPublic() {

        var userData = authHelper.getUser();
        var data = clientProfileService.getPublic(userData.getId());
        var result = clientProfileControllerMapper.toDomain(data);
        var response = ResponseAPI.<ClientProfileResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/me")
    public ResponseEntity<ResponseAPI<ClientProfileResponse>> updateMe(
            @Valid @RequestBody UpdateClientProfileRequest request) {

        var userData = authHelper.getUser();
        var dto = clientProfileControllerMapper.toDto(request);
        dto.setUserId(userData.getId());

        var data = clientProfileService.update(dto);
        var result = clientProfileControllerMapper.toDomain(data);
        var response = ResponseAPI.<ClientProfileResponse>builder()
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
        clientProfileService.deleteMe(userData.getId());
        var response = ResponseAPI.<ResponseMessage>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(new ResponseMessage("Client profile deleted"))
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}