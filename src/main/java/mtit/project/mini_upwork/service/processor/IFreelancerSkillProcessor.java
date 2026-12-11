package mtit.project.mini_upwork.service.processor;

import mtit.project.mini_upwork.service.dto.skill.FreelancerSkillDto;
import mtit.project.mini_upwork.service.dto.skill.FreelancerSkillResponseDto;

import java.util.List;

public interface IFreelancerSkillProcessor {
    List<FreelancerSkillResponseDto> getMySkills(Long userId);

    FreelancerSkillResponseDto addSkill(FreelancerSkillDto dto);

    List<FreelancerSkillResponseDto> replaceSkills(Long userId, List<FreelancerSkillDto> dtos);

    void removeSkill(Long userId, Long skillId);
}