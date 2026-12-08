package mtit.project.mini_upwork.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.repository.model.enumeration.Permission;
import mtit.project.mini_upwork.service.dto.skill.FreelancerSkillDto;
import mtit.project.mini_upwork.service.dto.skill.FreelancerSkillResponseDto;
import mtit.project.mini_upwork.service.processor.IFreelancerSkillProcessor;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j(topic = "FREELANCER-SKILL-SERVICE")
@Service
@RequiredArgsConstructor
public class FreelancerSkillService {

    private final IFreelancerSkillProcessor freelancerSkillProcessor;
    private final IEligibilityRoleValidator roleValidator;

    @Transactional(readOnly = true)
    public List<FreelancerSkillResponseDto> getMySkills(Long userId) {
        roleValidator.validate(userId, Permission.SKILL_VIEW);
        return freelancerSkillProcessor.getMySkills(userId);
    }

    @Transactional
    public FreelancerSkillResponseDto addSkill(Long userId, FreelancerSkillDto dto) {
        roleValidator.validate(userId, Permission.SKILL_ADD);
        dto.setFreelancerUserId(userId);
        return freelancerSkillProcessor.addSkill(dto);
    }

    @Transactional
    public List<FreelancerSkillResponseDto> replaceSkills(Long userId, List<FreelancerSkillDto> dtos) {
        roleValidator.validate(userId, Permission.SKILL_UPDATE);
        return freelancerSkillProcessor.replaceSkills(userId, dtos);
    }

    @Transactional
    public void removeSkill(Long userId, Long skillId) {
        roleValidator.validate(userId, Permission.SKILL_REMOVE);
        freelancerSkillProcessor.removeSkill(userId, skillId);
    }
}