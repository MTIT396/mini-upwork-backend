package mtit.project.mini_upwork.controller.process.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.ResponseAPI;
import mtit.project.mini_upwork.controller.dto.user.UpdateUserRequest;
import mtit.project.mini_upwork.controller.mapper.user.UserControllerMapper;
import mtit.project.mini_upwork.helper.AuthHelper;
import mtit.project.mini_upwork.service.UserService;
import mtit.project.mini_upwork.service.dto.user.UserDto;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;
    private final UserControllerMapper userControllerMapper;
    private final AuthHelper authHelper;

    @GetMapping("/me")
    public ResponseEntity<ResponseAPI<?>> getUserInfo() {
        var getUserData = authHelper.getUser();
        var data = userService.getUserDataByUserName(getUserData.getUsername());
        var result = ResponseAPI.builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(userControllerMapper.toDomain(data))
                .build();
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<ResponseAPI<?>> getAllUser(@RequestParam Integer currentPage, @RequestParam Integer pageSize) {
        Pageable pageable = PageRequest.of(currentPage - 1, pageSize);
        var data = userService.getAllUser(pageable);
        var formatData = userControllerMapper.toDomainPageable(data);
        var result = ResponseAPI.builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(formatData)
                .build();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseAPI<?>> getUser( @PathVariable Long id) {
        UserDto data = userService.getUserDataById(id);
        var result = ResponseAPI.builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(userControllerMapper.toDomain(data))
                .build();
        return ResponseEntity.ok(result);
    }

    @PutMapping("/me")
    public ResponseEntity<ResponseAPI<?>> updateUser(@RequestBody UpdateUserRequest request) {
        var userData = authHelper.getUser();
        var data = userService.editUser(userControllerMapper.toDto(request), userData);
        var result = ResponseAPI.builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(userControllerMapper.toDomain(data))
                .build();
        return ResponseEntity.ok(result);
    }
}
