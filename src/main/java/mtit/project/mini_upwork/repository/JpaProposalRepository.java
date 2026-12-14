package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.JpaProposal;
import mtit.project.mini_upwork.repository.model.enumeration.ProposalStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;

import java.util.*;

public interface JpaProposalRepository extends JpaRepository<JpaProposal, Long> {
    boolean existsByJobIdAndFreelancerUserId(Long jobId, Long freelancerUserId);

    @Query("select p.jobId from JpaProposal p where p.id = :id")
    Optional<Long> findJobIdById(@Param("id") Long id);

    Page<JpaProposal> findByJobId(Long jobId, Pageable pageable);

    Page<JpaProposal> findByFreelancerUserId(Long freelancerUserId, Pageable pageable);

    List<JpaProposal> findByJobIdAndStatus(Long jobId, ProposalStatus status);
}
