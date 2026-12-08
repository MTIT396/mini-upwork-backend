package mtit.project.mini_upwork.service.provider.internal.skill;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.repository.JpaFreelancerSkillRepository;
import mtit.project.mini_upwork.repository.model.JpaFreelancerSkill;
import mtit.project.mini_upwork.service.provider.IFreelancerSkillProvider;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultFreelancerSkillProvider implements IFreelancerSkillProvider {

    private final JpaFreelancerSkillRepository jpaFreelancerSkillRepository;

    @Override
    public List<JpaFreelancerSkill> findByFreelancerUserId(Long userId) {
        return jpaFreelancerSkillRepository.findAllByIdFreelancerUserId(userId);
    }

    @Override
    public boolean exists(Long userId, Long skillId) {
        return jpaFreelancerSkillRepository
                .existsByIdFreelancerUserIdAndIdSkillId(userId, skillId);
    }

    @Override
    public JpaFreelancerSkill save(JpaFreelancerSkill entity) {
        return jpaFreelancerSkillRepository.save(entity);
    }

    @Override
    public void delete(Long userId, Long skillId) {
        jpaFreelancerSkillRepository
                .deleteByIdFreelancerUserIdAndIdSkillId(userId, skillId);
    }

    @Override
    public void deleteAllByFreelancerUserId(Long userId) {
        jpaFreelancerSkillRepository.deleteAllByIdFreelancerUserId(userId);
    }

    @Override
    public void saveAll(List<JpaFreelancerSkill> entities) {
        jpaFreelancerSkillRepository.saveAll(entities);
    }
}