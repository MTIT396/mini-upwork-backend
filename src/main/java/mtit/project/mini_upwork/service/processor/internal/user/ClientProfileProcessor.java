package mtit.project.mini_upwork.service.processor.internal.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.exception.DuplicateDataException;
import mtit.project.mini_upwork.repository.model.JpaClientProfile;
import mtit.project.mini_upwork.service.dto.user.ClientProfileDto;
import mtit.project.mini_upwork.service.mapper.user.ClientProfileServiceMapper;
import mtit.project.mini_upwork.service.provider.IClientProfileProvider;
import org.springframework.stereotype.Component;

@Slf4j(topic = "CLIENT-PROFILE-PROCESSOR")
@Component
@RequiredArgsConstructor
public class ClientProfileProcessor {

    private final IClientProfileProvider clientProfileProvider;
    private final ClientProfileServiceMapper clientProfileServiceMapper;

    public JpaClientProfile createProfile(ClientProfileDto dto) {
        if (clientProfileProvider.existsByUserId(dto.getUserId())) {
            throw new DuplicateDataException(
                    "Client profile already exists for user: " + dto.getUserId());
        }
        log.info("Creating client profile for user {}", dto.getUserId());
        var entity = clientProfileServiceMapper.toEntity(dto);
        return clientProfileProvider.save(entity);
    }

    public JpaClientProfile getByUserId(Long userId) {
        return clientProfileProvider.getByUserIdOrThrow(userId);
    }

    public JpaClientProfile updateProfile(ClientProfileDto dto) {
        var existing = clientProfileProvider.getByUserIdOrThrow(dto.getUserId());
        log.info("Updating client profile for user {}", dto.getUserId());
        clientProfileServiceMapper.updateEntity(existing, dto);
        return clientProfileProvider.save(existing);
    }

    public void deleteByUserId(Long userId) {
        var existing = clientProfileProvider.getByUserIdOrThrow(userId);
        log.info("Deleting client profile for user {}", userId);
        clientProfileProvider.deleteByUserId(existing.getUserId());
    }
}