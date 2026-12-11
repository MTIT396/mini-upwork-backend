package mtit.project.mini_upwork.service.provider.internal.skill;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.repository.JpaSkillRepository;
import mtit.project.mini_upwork.repository.model.JpaSkill;
import mtit.project.mini_upwork.service.provider.ISkillProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DefaultSkillProvider implements ISkillProvider {

    private final JpaSkillRepository jpaSkillRepository;

    @Override
    public Optional<JpaSkill> findById(Long id) {
        return jpaSkillRepository.findById(id);
    }

    @Override
    public JpaSkill getByIdOrThrow(Long id) {
        return jpaSkillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Skill not found: " + id));
    }

    @Override
    public Optional<JpaSkill> findByName(String name) {
        return jpaSkillRepository.findByName(name);
    }

    @Override
    public boolean existsByName(String name) {
        return jpaSkillRepository.existsByName(name);
    }

    @Override
    public List<JpaSkill> findAllActive() {
        return jpaSkillRepository.findAllByIsActiveTrueOrderByNameAsc();
    }

    @Override
    public List<JpaSkill> findAll() {
        return jpaSkillRepository.findAll();
    }

    @Override
    public JpaSkill save(JpaSkill entity) {
        return jpaSkillRepository.save(entity);
    }
}