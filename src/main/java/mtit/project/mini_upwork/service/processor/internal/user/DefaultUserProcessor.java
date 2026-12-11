package mtit.project.mini_upwork.service.processor.internal.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import mtit.project.mini_upwork.repository.JpaUserRepository;
import mtit.project.mini_upwork.repository.model.JpaUser;
import mtit.project.mini_upwork.service.dto.user.UserDto;
import mtit.project.mini_upwork.service.mapper.user.UserServiceMapper;
import mtit.project.mini_upwork.service.processor.IUserProcessor;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "SERVICE-USER-PROCESSOR")
public class DefaultUserProcessor implements IUserProcessor {
    private final JpaUserRepository jpaUserRepository;
    private final UserServiceMapper userServiceMapper;

    @Override
    public JpaUser edit(UserDto userData, UserDto ownerDto) {
        var mergeData = userServiceMapper.merge(ownerDto, userData);
        log.info("merge data: {}", mergeData);
        var dataUpdate = userServiceMapper.toJpa(mergeData);
        return jpaUserRepository.save(dataUpdate);
    }
}
