package mtit.project.mini_upwork.service.processor;

import mtit.project.mini_upwork.repository.model.JpaSkill;
import mtit.project.mini_upwork.service.dto.skill.SkillDto;

import java.util.List;

public interface ISkillProcessor {
    List<JpaSkill> getAll();

    List<JpaSkill> getAllActive();

    JpaSkill getById(Long id);

    JpaSkill create(SkillDto dto);

    JpaSkill update(Long id, SkillDto dto);

    JpaSkill updateStatus(Long id, Boolean isActive);
}