package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.JpaJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaJobRepository
        extends JpaRepository<JpaJob, Long>, JpaSpecificationExecutor<JpaJob> {

    Optional<JpaJob> findByIdAndClientUserId(Long id, Long clientUserId);

    boolean existsByIdAndClientUserId(Long id, Long clientUserId);

    boolean existsByCategoryId(Long categoryId);
}