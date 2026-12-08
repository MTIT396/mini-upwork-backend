package mtit.project.mini_upwork.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.repository.model.enumeration.Permission;
import mtit.project.mini_upwork.service.dto.user.FreelancerProfileDto;
import mtit.project.mini_upwork.service.mapper.user.FreelancerProfileServiceMapper;
import mtit.project.mini_upwork.service.processor.internal.user.FreelancerProfileProcessor;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j(topic = "FREELANCER-PROFILE-SERVICE")
@Service
@RequiredArgsConstructor
public class FreelancerProfileService  {

    private final FreelancerProfileProcessor freelancerProfileProcessor;
    private final FreelancerProfileServiceMapper freelancerProfileServiceMapper;
    private final IEligibilityRoleValidator roleValidator;

    @Transactional
    public FreelancerProfileDto create(FreelancerProfileDto dto) {
        roleValidator.validate(dto.getUserId(), Permission.PROFILE_CREATE);
        var entity = freelancerProfileProcessor.createProfile(dto);
        return freelancerProfileServiceMapper.toInfoDto(entity);
    }

    @Transactional(readOnly = true)
    public FreelancerProfileDto getMe(Long userId) {
        roleValidator.validate(userId, Permission.PROFILE_VIEW);
        var entity = freelancerProfileProcessor.getByUserId(userId);
        return freelancerProfileServiceMapper.toInfoDto(entity);
    }

    @Transactional(readOnly = true)
    public FreelancerProfileDto getPublic(Long userId) {
        var entity = freelancerProfileProcessor.getByUserId(userId);
        return freelancerProfileServiceMapper.toInfoDto(entity);
    }

    @Transactional
    public FreelancerProfileDto update(FreelancerProfileDto dto) {
        roleValidator.validate(dto.getUserId(), Permission.PROFILE_UPDATE);
        var entity = freelancerProfileProcessor.updateProfile(dto);
        return freelancerProfileServiceMapper.toInfoDto(entity);
    }

    @Transactional
    public void deleteMe(Long userId) {
        roleValidator.validate(userId, Permission.PROFILE_DELETE);
        freelancerProfileProcessor.deleteByUserId(userId);
    }
}