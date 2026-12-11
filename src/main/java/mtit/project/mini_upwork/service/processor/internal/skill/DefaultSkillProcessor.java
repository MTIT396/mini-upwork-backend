package mtit.project.mini_upwork.service.processor.internal.skill;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.exception.DuplicateDataException;
import mtit.project.mini_upwork.repository.model.JpaSkill;
import mtit.project.mini_upwork.service.dto.skill.SkillDto;
import mtit.project.mini_upwork.service.mapper.skill.SkillServiceMapper;
import mtit.project.mini_upwork.service.processor.ISkillProcessor;
import mtit.project.mini_upwork.service.provider.ISkillProvider;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j(topic = "SKILL-PROCESSOR")
@Component
@RequiredArgsConstructor
public class DefaultSkillProcessor implements ISkillProcessor {

    private final ISkillProvider skillProvider;
    private final SkillServiceMapper skillServiceMapper;

    @Override
    public List<JpaSkill> getAll() {
        return skillProvider.findAll();
    }

    @Override
    public List<JpaSkill> getAllActive() {
        return skillProvider.findAllActive();
    }

    @Override
    public JpaSkill getById(Long id) {
        return skillProvider.getByIdOrThrow(id);
    }

    @Override
    public JpaSkill create(SkillDto dto) {
        if (skillProvider.existsByName(dto.getName())) {
            throw new DuplicateDataException("Skill already exists: " + dto.getName());
        }
        log.info("Creating skill {}", dto.getName());
        var entity = skillServiceMapper.toEntity(dto);
        entity.setIsActive(true);
        return skillProvider.save(entity);
    }

    @Override
    public JpaSkill update(Long id, SkillDto dto) {
        var existing = skillProvider.getByIdOrThrow(id);
        if (!existing.getName().equals(dto.getName())
                && skillProvider.existsByName(dto.getName())) {
            throw new DuplicateDataException("Skill name already exists: " + dto.getName());
        }
        log.info("Updating skill {}", id);
        existing.setName(dto.getName());
        return skillProvider.save(existing);
    }

    @Override
    public JpaSkill updateStatus(Long id, Boolean isActive) {
        var existing = skillProvider.getByIdOrThrow(id);
        log.info("Updating skill {} status to {}", id, isActive);
        existing.setIsActive(isActive);
        return skillProvider.save(existing);
    }
}