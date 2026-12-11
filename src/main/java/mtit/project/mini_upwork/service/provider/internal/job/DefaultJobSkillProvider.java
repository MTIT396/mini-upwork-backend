package mtit.project.mini_upwork.service.provider.internal.job;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.repository.JpaJobSkillRepository;
import mtit.project.mini_upwork.repository.model.JpaJobSkill;
import mtit.project.mini_upwork.service.provider.IJobSkillProvider;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultJobSkillProvider implements IJobSkillProvider {

    private final JpaJobSkillRepository jpaJobSkillRepository;

    @Override
    public List<JpaJobSkill> findByJobId(Long jobId) {
        return jpaJobSkillRepository.findAllByIdJobId(jobId);
    }

    @Override
    public void deleteAllByJobId(Long jobId) {
        jpaJobSkillRepository.deleteAllByIdJobId(jobId);
    }

    @Override
    public void saveAll(List<JpaJobSkill> entities) {
        jpaJobSkillRepository.saveAll(entities);
    }
}