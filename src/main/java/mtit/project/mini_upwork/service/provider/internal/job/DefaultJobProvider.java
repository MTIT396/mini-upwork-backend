package mtit.project.mini_upwork.service.provider.internal.job;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.repository.JpaJobRepository;
import mtit.project.mini_upwork.repository.model.JpaJob;
import mtit.project.mini_upwork.repository.specification.JobSpecification;
import mtit.project.mini_upwork.service.dto.job.JobSearchCriteria;
import mtit.project.mini_upwork.service.provider.IJobProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DefaultJobProvider implements IJobProvider {

    private final JpaJobRepository jpaJobRepository;

    @Override
    public Optional<JpaJob> findById(Long id) {
        return jpaJobRepository.findById(id);
    }

    @Override
    public Optional<JpaJob> findByIdAndClientUserId(Long id, Long clientUserId) {
        return jpaJobRepository.findByIdAndClientUserId(id, clientUserId);
    }

    @Override
    public JpaJob getByIdOrThrow(Long id) {
        return jpaJobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Job not found: " + id));
    }

    @Override
    public JpaJob getByIdAndClientUserIdOrThrow(Long id, Long clientUserId) {
        return jpaJobRepository.findByIdForUpdate(id)
                .filter(job -> job.getClientUserId().equals(clientUserId))
                .orElseThrow(() -> new ResourceNotFound(
                        "Job not found or not owned by client: " + id));
    }

    @Override
    public boolean existsByCategoryId(Long categoryId) {
        return jpaJobRepository.existsByCategoryId(categoryId);
    }

    @Override
    public boolean existsByIdAndClientUserId(Long id, Long clientUserId) {
        return jpaJobRepository.existsByIdAndClientUserId(id, clientUserId);
    }

    @Override
    public Page<JpaJob> search(JobSearchCriteria c, Pageable pageable) {
        Specification<JpaJob> spec = Specification
                .where(JobSpecification.hasKeyword(c.getKeyword()))
                .and(JobSpecification.hasCategory(c.getCategoryId()))
                .and(JobSpecification.hasSkillIds(c.getSkillIds()))
                .and(JobSpecification.hasBudgetType(c.getBudgetType()))
                .and(JobSpecification.hasMinBudget(c.getMinBudget()))
                .and(JobSpecification.hasMaxBudget(c.getMaxBudget()))
                .and(JobSpecification.hasCurrency(c.getCurrencyCode()))
                .and(JobSpecification.hasStatus(c.getStatus()))
                .and(JobSpecification.hasClientUserId(c.getClientUserId()));
        return jpaJobRepository.findAll(spec, pageable);
    }

    @Override
    public JpaJob save(JpaJob entity) {
        return jpaJobRepository.save(entity);
    }

    @Override
    public void delete(JpaJob entity) {
        jpaJobRepository.delete(entity);
    }
}
