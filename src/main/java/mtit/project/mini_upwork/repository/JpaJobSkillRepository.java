package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.JobSkillId;
import mtit.project.mini_upwork.repository.model.JpaJobSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaJobSkillRepository
        extends JpaRepository<JpaJobSkill, JobSkillId> {

    List<JpaJobSkill> findAllByIdJobId(Long jobId);

    void deleteAllByIdJobId(Long jobId);
}