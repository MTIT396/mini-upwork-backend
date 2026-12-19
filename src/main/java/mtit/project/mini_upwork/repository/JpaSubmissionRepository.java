package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.JpaSubmission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface JpaSubmissionRepository extends JpaRepository<JpaSubmission, Long> {
    Page<JpaSubmission> findByMilestoneId(Long milestoneId, Pageable pageable);

    Optional<JpaSubmission> findFirstByMilestoneIdOrderByVersionDesc(Long milestoneId);

    boolean existsByMilestoneId(Long milestoneId);

    @Query("select s.contractId from JpaSubmission s where s.id = :id")
    Optional<Long> findContractIdById(@Param("id") Long id);
}
