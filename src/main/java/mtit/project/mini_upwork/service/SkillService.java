package mtit.project.mini_upwork.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.repository.model.enumeration.Permission;
import mtit.project.mini_upwork.service.dto.skill.SkillDto;
import mtit.project.mini_upwork.service.mapper.skill.SkillServiceMapper;
import mtit.project.mini_upwork.service.processor.ISkillProcessor;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j(topic = "SKILL-SERVICE")
@Service
@RequiredArgsConstructor
public class SkillService {

    private final ISkillProcessor skillProcessor;
    private final SkillServiceMapper skillServiceMapper;
    private final IEligibilityRoleValidator roleValidator;

    @Transactional(readOnly = true)
    public List<SkillDto> getAllActive() {
        return skillServiceMapper.toInfoDtoList(skillProcessor.getAllActive());
    }

    @Transactional(readOnly = true)
    public List<SkillDto> getAll(Long userId) {
        roleValidator.validate(userId, Permission.SKILL_VIEW);
        return skillServiceMapper.toInfoDtoList(skillProcessor.getAll());
    }

    @Transactional(readOnly = true)
    public SkillDto getById(Long id) {
        return skillServiceMapper.toInfoDto(skillProcessor.getById(id));
    }

    @Transactional
    public SkillDto create(Long userId, SkillDto dto) {
        roleValidator.validate(userId, Permission.SKILL_ADD);
        var entity = skillProcessor.create(dto);
        return skillServiceMapper.toInfoDto(entity);
    }

    @Transactional
    public SkillDto update(Long userId, Long id, SkillDto dto) {
        roleValidator.validate(userId, Permission.SKILL_UPDATE);
        var entity = skillProcessor.update(id, dto);
        return skillServiceMapper.toInfoDto(entity);
    }

    @Transactional
    public SkillDto updateStatus(Long userId, Long id, Boolean isActive) {
        roleValidator.validate(userId, Permission.SKILL_UPDATE);
        var entity = skillProcessor.updateStatus(id, isActive);
        return skillServiceMapper.toInfoDto(entity);
    }
}