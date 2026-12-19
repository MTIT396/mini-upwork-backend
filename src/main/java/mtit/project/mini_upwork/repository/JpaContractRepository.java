package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.JpaContract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;

import java.util.*;

public interface JpaContractRepository extends JpaRepository<JpaContract, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select c from JpaContract c where c.id = :id")
    Optional<JpaContract> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);

    boolean existsByJobId(Long jobId);

    Page<JpaContract> findByClientUserIdOrFreelancerUserId(Long clientUserId, Long freelancerUserId, Pageable pageable);

    Optional<JpaContract> findByIdAndClientUserId(Long id, Long userId);

    Optional<JpaContract> findByIdAndFreelancerUserId(Long id, Long userId);
}
