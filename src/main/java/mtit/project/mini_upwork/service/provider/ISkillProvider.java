package mtit.project.mini_upwork.service.provider;

import mtit.project.mini_upwork.repository.model.JpaSkill;

import java.util.List;
import java.util.Optional;

public interface ISkillProvider {
    Optional<JpaSkill> findById(Long id);

    JpaSkill getByIdOrThrow(Long id);

    Optional<JpaSkill> findByName(String name);

    boolean existsByName(String name);

    List<JpaSkill> findAllActive();

    List<JpaSkill> findAll();

    JpaSkill save(JpaSkill entity);
}