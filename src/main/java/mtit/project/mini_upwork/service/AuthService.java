package mtit.project.mini_upwork.service;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.exception.DuplicateDataException;
import mtit.project.mini_upwork.exception.ExpiredException;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.repository.JpaUserRepository;
import mtit.project.mini_upwork.service.dto.auth.*;
import mtit.project.mini_upwork.service.mapper.auth.AuthServiceMapper;
import mtit.project.mini_upwork.service.mapper.user.UserServiceMapper;
import jakarta.transaction.Transactional;
import mtit.project.mini_upwork.service.processor.IAuthProcessor;
import jakarta.mail.MessagingException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;


@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final JpaUserRepository jpaUserRepository;
    private final IAuthProcessor processor;
    private final AuthServiceMapper mapper;
    private final UserServiceMapper userServiceMapper;
    private final RedisTemplate<String, Object> redisTemplate;


    @Transactional
    public SignUpResponseDto createNewUser(SignUpRequestDto request) throws MessagingException {
        if (jpaUserRepository.findByUsername(request.getUsername()).isPresent() ||
                jpaUserRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateDataException("Username or email already exists.");
        }
        var data = processor.createNewUser(request);
        var formatData = userServiceMapper.toDto(data);
        return mapper.toDto(formatData);
    }

    public SignInResponseDto signIn(SignInRequestDto request) {
        var user = jpaUserRepository.findByUsername(request.getInputAccount())
                .or(() -> jpaUserRepository.findByEmail(request.getInputAccount()))
                .orElseThrow(() -> new ResourceNotFound("User not found."));
        return processor.signIn(request, userServiceMapper.toDto(user));
    }

    @Transactional
    public VerifyAccountDto verifyAccount(String otp) {
        String key = "otp:" + otp;
        if (!redisTemplate.hasKey(key)) throw new ExpiredException("OTP is not found or already used.");
        String getUsername = (String) (redisTemplate.opsForValue().get(key));
        redisTemplate.delete(key);
        return processor.active(getUsername);
    }

}
