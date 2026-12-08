package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.FreelancerSkillId;
import mtit.project.mini_upwork.repository.model.JpaFreelancerSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaFreelancerSkillRepository
        extends JpaRepository<JpaFreelancerSkill, FreelancerSkillId> {

    List<JpaFreelancerSkill> findAllByIdFreelancerUserId(Long freelancerUserId);

    boolean existsByIdFreelancerUserIdAndIdSkillId(Long freelancerUserId, Long skillId);

    void deleteByIdFreelancerUserIdAndIdSkillId(Long freelancerUserId, Long skillId);

    void deleteAllByIdFreelancerUserId(Long freelancerUserId);
}