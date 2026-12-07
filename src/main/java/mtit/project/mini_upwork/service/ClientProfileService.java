package mtit.project.mini_upwork.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.repository.model.enumeration.Permission;
import mtit.project.mini_upwork.service.dto.user.ClientProfileDto;
import mtit.project.mini_upwork.service.mapper.user.ClientProfileServiceMapper;
import mtit.project.mini_upwork.service.processor.internal.user.ClientProfileProcessor;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j(topic = "CLIENT-PROFILE-SERVICE")
@Service
@RequiredArgsConstructor
public class ClientProfileService {

    private final ClientProfileProcessor clientProfileProcessor;
    private final ClientProfileServiceMapper clientProfileServiceMapper;
    private final IEligibilityRoleValidator roleValidator;

    @Transactional
    public ClientProfileDto create(ClientProfileDto dto) {
        roleValidator.validate(dto.getUserId(), Permission.PROFILE_CREATE);
        var entity = clientProfileProcessor.createProfile(dto);
        return clientProfileServiceMapper.toDto(entity);
    }

    @Transactional(readOnly = true)
    public ClientProfileDto getMe(Long userId) {
        roleValidator.validate(userId, Permission.PROFILE_VIEW);
        var entity = clientProfileProcessor.getByUserId(userId);
        return clientProfileServiceMapper.toDto(entity);
    }

    @Transactional(readOnly = true)
    public ClientProfileDto getPublic(Long userId) {
        // Public — không check permission
        var entity = clientProfileProcessor.getByUserId(userId);
        return clientProfileServiceMapper.toDto(entity);
    }

    @Transactional
    public ClientProfileDto update(ClientProfileDto dto) {
        roleValidator.validate(dto.getUserId(), Permission.PROFILE_UPDATE);
        var entity = clientProfileProcessor.updateProfile(dto);
        return clientProfileServiceMapper.toDto(entity);
    }

    @Transactional
    public void deleteMe(Long userId) {
        roleValidator.validate(userId, Permission.PROFILE_DELETE);
        clientProfileProcessor.deleteByUserId(userId);
    }
}