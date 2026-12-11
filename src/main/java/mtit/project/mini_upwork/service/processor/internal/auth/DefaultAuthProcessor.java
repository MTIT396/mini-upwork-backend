package mtit.project.mini_upwork.service.processor.internal.auth;

import jakarta.mail.MessagingException;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.repository.model.enumeration.Gender;
import mtit.project.mini_upwork.service.dto.auth.SignInRequestDto;
import mtit.project.mini_upwork.service.dto.auth.SignInResponseDto;
import mtit.project.mini_upwork.service.dto.auth.SignUpRequestDto;
import mtit.project.mini_upwork.service.dto.auth.VerifyAccountDto;
import mtit.project.mini_upwork.service.dto.user.UserDto;
import mtit.project.mini_upwork.service.processor.IEmailProcessor;
import mtit.project.mini_upwork.util.jwt.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.transaction.Transactional;
import mtit.project.mini_upwork.repository.JpaUserRepository;
import mtit.project.mini_upwork.service.mapper.user.UserServiceMapper;
import org.springframework.stereotype.Component;
import mtit.project.mini_upwork.service.processor.IAuthProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.repository.model.JpaUser;

import java.util.concurrent.TimeUnit;


@Component
@RequiredArgsConstructor
@Slf4j(topic = "SERVICE-AUTH-PROCESSOR")
public class DefaultAuthProcessor implements IAuthProcessor {
    private final JpaUserRepository jpaUserRepository;
    private final UserServiceMapper userServiceMapper;
    private final PasswordEncoder passwordEncoder;
    private final IEmailProcessor emailProcessor;
    private final JwtUtil jwtUtil;
    @Value("${mini-upwork.expire.hour}")
    private int expireTimeByHour;
    @Value("${mini-upwork.expire.minute}")
    private int expireTimeByMinute;

    @Override
    @Transactional
    public JpaUser createNewUser(SignUpRequestDto request) throws MessagingException {
        var user = UserDto.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .active(false)
                .gender(Gender.MALE)
                .name("")
                .build();
        var savedUser = jpaUserRepository.save(userServiceMapper.toJpa(user));
        emailProcessor.sendOtp(userServiceMapper.toDto(savedUser));
        return savedUser;
    }

    @Override
    public SignInResponseDto signIn(SignInRequestDto request, UserDto user) {
        Long expiredTime = TimeUnit.HOURS.toMillis(expireTimeByHour);
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResourceNotFound("Wrong password.");
        }
        return SignInResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .active(user.getActive())
                .accessToken(jwtUtil.generateToken(user.getUsername(), expiredTime))
                .build();
    }

    @Override
    @Transactional
    public VerifyAccountDto active(String username) {
        Long expiredTime = TimeUnit.HOURS.toMillis(expireTimeByHour);
        log.info("Get username: {}", username);
        var userData = jpaUserRepository.findByUsername(username);
        if (userData.isEmpty()) throw new ResourceNotFound("User not found.");
        userData.ifPresent(jpaUser -> jpaUser.setActive(true));
        return VerifyAccountDto.builder()
                .message("Verify account successfully.")
                .accessToken(jwtUtil.generateToken(username, expiredTime))
                .build();
    }

}
