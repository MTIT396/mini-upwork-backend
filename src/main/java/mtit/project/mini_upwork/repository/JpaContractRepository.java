package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.JpaContract;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaContractRepository extends JpaRepository<JpaContract, Long> {
    boolean existsByJobId(Long jobId);
}

