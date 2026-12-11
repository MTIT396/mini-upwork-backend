package mtit.project.mini_upwork.service.processor.internal.skill;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.exception.DuplicateDataException;
import mtit.project.mini_upwork.repository.model.FreelancerSkillId;
import mtit.project.mini_upwork.repository.model.JpaFreelancerSkill;
import mtit.project.mini_upwork.repository.model.JpaSkill;
import mtit.project.mini_upwork.service.dto.skill.FreelancerSkillDto;
import mtit.project.mini_upwork.service.dto.skill.FreelancerSkillResponseDto;
import mtit.project.mini_upwork.service.mapper.skill.FreelancerSkillServiceMapper;
import mtit.project.mini_upwork.service.processor.IFreelancerSkillProcessor;
import mtit.project.mini_upwork.service.provider.IFreelancerSkillProvider;
import mtit.project.mini_upwork.service.provider.ISkillProvider;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;


@Slf4j(topic = "FREELANCER-SKILL-PROCESSOR")
@Component
@RequiredArgsConstructor
public class DefaultFreelancerSkillProcessor implements IFreelancerSkillProcessor {

    private final IFreelancerSkillProvider freelancerSkillProvider;
    private final ISkillProvider skillProvider;
    private final FreelancerSkillServiceMapper freelancerSkillServiceMapper;

    @Override
    public List<FreelancerSkillResponseDto> getMySkills(Long userId) {
        var links = freelancerSkillProvider.findByFreelancerUserId(userId);
        return freelancerSkillServiceMapper.toDtoList(links);
    }

    @Override
    public FreelancerSkillResponseDto addSkill(FreelancerSkillDto dto) {
        var skill = skillProvider.getByIdOrThrow(dto.getSkillId());

        if (!Boolean.TRUE.equals(skill.getIsActive())) {
            throw new DuplicateDataException("Skill is inactive: " + skill.getName());
        }
        if (freelancerSkillProvider.exists(dto.getFreelancerUserId(), dto.getSkillId())) {
            throw new DuplicateDataException("Skill already added: " + skill.getName());
        }
        validateYears(dto.getYearsExperience());

        log.info("Adding skill {} to user {}", dto.getSkillId(), dto.getFreelancerUserId());

        var id = FreelancerSkillId.builder()
                .freelancerUserId(dto.getFreelancerUserId())
                .skillId(dto.getSkillId())
                .build();
        var entity = JpaFreelancerSkill.builder()
                .id(id)
                .skill(skill)
                .proficiencyLevel(dto.getProficiencyLevel())
                .yearsExperience(dto.getYearsExperience())
                .build();
        var saved = freelancerSkillProvider.save(entity);
        return freelancerSkillServiceMapper.toDto(saved);
    }

    @Override
    public List<FreelancerSkillResponseDto> replaceSkills(Long userId, List<FreelancerSkillDto> dtos) {
        var ids = dtos.stream().map(FreelancerSkillDto::getSkillId).toList();
        if (new HashSet<>(ids).size() != ids.size()) {
            throw new DuplicateDataException("Duplicate skillIds in request");
        }

        var skillMap = new HashMap<Long, JpaSkill>();
        for (var dto : dtos) {
            var skill = skillProvider.getByIdOrThrow(dto.getSkillId());
            if (!Boolean.TRUE.equals(skill.getIsActive())) {
                throw new DuplicateDataException("Skill is inactive: " + skill.getName());
            }
            validateYears(dto.getYearsExperience());
            skillMap.put(dto.getSkillId(), skill);
        }

        log.info("Replacing skills for user {} with {} items", userId, dtos.size());
        freelancerSkillProvider.deleteAllByFreelancerUserId(userId);

        var entities = dtos.stream()
                .map(dto -> {
                    var id = FreelancerSkillId.builder()
                            .freelancerUserId(userId)
                            .skillId(dto.getSkillId())
                            .build();
                    return JpaFreelancerSkill.builder()
                            .id(id)
                            .skill(skillMap.get(dto.getSkillId()))
                            .proficiencyLevel(dto.getProficiencyLevel())
                            .yearsExperience(dto.getYearsExperience())
                            .build();
                })
                .toList();
        freelancerSkillProvider.saveAll(entities);
        return getMySkills(userId);
    }

    @Override
    public void removeSkill(Long userId, Long skillId) {
        if (!freelancerSkillProvider.exists(userId, skillId)) {
            throw new DuplicateDataException("Skill not found on profile: " + skillId);
        }
        log.info("Removing skill {} from user {}", skillId, userId);
        freelancerSkillProvider.delete(userId, skillId);
    }

    private void validateYears(BigDecimal years) {
        if (years != null && years.compareTo(BigDecimal.ZERO) < 0) {
            throw new DuplicateDataException("years_experience must be >= 0");
        }
    }
}