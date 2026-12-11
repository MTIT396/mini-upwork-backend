package mtit.project.mini_upwork.service.provider;

import mtit.project.mini_upwork.repository.model.JpaJob;
import mtit.project.mini_upwork.service.dto.job.JobSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface IJobProvider {
    Optional<JpaJob> findById(Long id);

    Optional<JpaJob> findByIdAndClientUserId(Long id, Long clientUserId);

    JpaJob getByIdOrThrow(Long id);

    JpaJob getByIdAndClientUserIdOrThrow(Long id, Long clientUserId);

    boolean existsByCategoryId(Long categoryId);

    boolean existsByIdAndClientUserId(Long id, Long clientUserId);

    Page<JpaJob> search(JobSearchCriteria criteria, Pageable pageable);

    JpaJob save(JpaJob entity);

    void delete(JpaJob entity);
}