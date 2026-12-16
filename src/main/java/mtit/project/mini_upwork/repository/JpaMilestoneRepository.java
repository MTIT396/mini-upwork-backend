package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.JpaMilestone;
import mtit.project.mini_upwork.repository.model.enumeration.MilestoneStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.*;

public interface JpaMilestoneRepository extends JpaRepository<JpaMilestone, Long> {
    List<JpaMilestone> findByContractIdOrderBySequenceNo(Long contractId);

    @Query("select coalesce(sum(m.amount),0) from JpaMilestone m where m.contractId=:id and m.status <> :cancelled")
    BigDecimal sumActiveAmount(@Param("id") Long id, @Param("cancelled") MilestoneStatus cancelled);

    boolean existsByContractIdAndSequenceNo(Long c, Integer s);
}
