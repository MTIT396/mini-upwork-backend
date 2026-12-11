package mtit.project.mini_upwork.service.provider;

import mtit.project.mini_upwork.repository.model.JpaJobSkill;

import java.util.List;

public interface IJobSkillProvider {
    List<JpaJobSkill> findByJobId(Long jobId);

    void deleteAllByJobId(Long jobId);

    void saveAll(List<JpaJobSkill> entities);
}