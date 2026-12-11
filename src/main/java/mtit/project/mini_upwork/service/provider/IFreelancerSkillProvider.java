package mtit.project.mini_upwork.service.provider;

import mtit.project.mini_upwork.repository.model.JpaFreelancerSkill;

import java.util.List;

public interface IFreelancerSkillProvider {
    List<JpaFreelancerSkill> findByFreelancerUserId(Long userId);

    boolean exists(Long userId, Long skillId);

    JpaFreelancerSkill save(JpaFreelancerSkill entity);

    void delete(Long userId, Long skillId);

    void deleteAllByFreelancerUserId(Long userId);

    void saveAll(List<JpaFreelancerSkill> entities);
}