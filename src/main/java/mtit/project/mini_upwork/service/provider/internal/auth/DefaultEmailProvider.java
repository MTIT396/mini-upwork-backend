package mtit.project.mini_upwork.service.provider.internal.auth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.service.provider.IEmailProvider;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import mtit.project.mini_upwork.repository.JpaUserRepository;
import mtit.project.mini_upwork.service.mapper.user.UserServiceMapper;
import mtit.project.mini_upwork.repository.model.JpaUser;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "SERVICE-EMAIL-PROVIDER")
public class DefaultEmailProvider implements IEmailProvider {
    private final RedisTemplate<String, Object> redisTemplate;
    private final JpaUserRepository jpaUserRepository;
    private final UserServiceMapper userServiceMapper;

    @Override
    public Optional<JpaUser> getUserFromOtp(String otp) throws Exception {
        String key = "otp:" + otp;
        if (!redisTemplate.hasKey(key)) throw new Exception("OTP is not found or already used.");
        String getUsername = (String) redisTemplate.opsForValue().get(key);
        var userData = jpaUserRepository.findByUsername(getUsername).orElseThrow(() -> new Exception("User not found."));
        return Optional.of(userData);
    }
}
