package mtit.project.mini_upwork.controller.process.auth;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.ResponseMessage;
import mtit.project.mini_upwork.controller.dto.auth.SignInRequest;
import mtit.project.mini_upwork.controller.dto.auth.SignUpRequest;
import mtit.project.mini_upwork.controller.dto.auth.SignUpResponse;
import mtit.project.mini_upwork.controller.dto.auth.SignInResponse;
import mtit.project.mini_upwork.controller.dto.auth.VerifyAccountRequest;
import mtit.project.mini_upwork.controller.mapper.auth.AuthControllerMapper;
import mtit.project.mini_upwork.exception.MissingFieldException;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.service.AuthService;
import mtit.project.mini_upwork.util.jwt.CookieUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import mtit.project.mini_upwork.common.web.response.ResponseAPI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import mtit.project.mini_upwork.util.jwt.JwtUtil;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthService authService;
    private final AuthControllerMapper authControllerMapper;
    private final JwtUtil jwtUtil;
    @Value("${mini-upwork.expire.day}")
    private Integer expireTimeCookieByDay;

    @PostMapping("sign-up")
    public ResponseEntity<ResponseAPI<?>> createNewUser(@Valid @RequestBody SignUpRequest request) throws MessagingException {
        log.info("Create new user: {}", request);
        if (request.getUsername().isEmpty() || request.getPassword().isEmpty() || request.getEmail().isEmpty())
            throw new MissingFieldException("Missing field.");
        var data = authService.createNewUser(authControllerMapper.toDto(request));
        var result = authControllerMapper.toDomain(data);
        var response = ResponseAPI.<SignUpResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("sign-in")
    public ResponseEntity<ResponseAPI<?>> signIn(@RequestBody SignInRequest request, HttpServletResponse response) {
        if (request.getInputAccount().isEmpty() || request.getPassword().isEmpty())
            throw new MissingFieldException("Missing field.");
        var data = authService.signIn(authControllerMapper.toDto(request));
        var result = authControllerMapper.toDomain(data);
        var resp = ResponseAPI.<SignInResponse>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(result)
                .build();
        CookieUtil.addRefreshTokenCookie(response, jwtUtil, data.getUsername(), expireTimeCookieByDay);
        return ResponseEntity.status(HttpStatus.OK).body(resp);
    }

    @PostMapping("verify-account")
    public ResponseEntity<ResponseAPI<?>> verifyAccount(@RequestBody VerifyAccountRequest request) {
        var data = authService.verifyAccount(request.getOtp());
        var returnData = authControllerMapper.toDomain(data);
        var response = ResponseAPI.builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(returnData)
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("logout")
    public ResponseEntity<ResponseAPI<?>> logout(HttpServletRequest request, HttpServletResponse response) {
        CookieUtil.getCookieValue(request, "refresh_token")
                .orElseThrow(() -> new ResourceNotFound("Refresh token not found."));
        CookieUtil.deleteCookie(response, "refresh_token", "/");
        var resp = ResponseAPI.builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(new ResponseMessage("Logout successful."))
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(resp);
    }
}
