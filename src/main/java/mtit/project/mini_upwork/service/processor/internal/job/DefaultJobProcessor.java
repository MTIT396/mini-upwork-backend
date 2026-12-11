package mtit.project.mini_upwork.service.processor.internal.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.exception.DuplicateDataException;
import mtit.project.mini_upwork.exception.MissingFieldException;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.exception.ValidationFailedException;
import mtit.project.mini_upwork.repository.model.JobSkillId;
import mtit.project.mini_upwork.repository.model.JpaJob;
import mtit.project.mini_upwork.repository.model.JpaJobSkill;
import mtit.project.mini_upwork.repository.model.enumeration.JobStatus;
import mtit.project.mini_upwork.service.dto.job.JobDto;
import mtit.project.mini_upwork.service.dto.job.JobSearchCriteria;
import mtit.project.mini_upwork.service.processor.IJobProcessor;
import mtit.project.mini_upwork.service.provider.IJobCategoryProvider;
import mtit.project.mini_upwork.service.provider.IJobProvider;
import mtit.project.mini_upwork.service.provider.IJobSkillProvider;
import mtit.project.mini_upwork.service.provider.ISkillProvider;
import mtit.project.mini_upwork.service.provider.IClientProfileProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;

@Slf4j(topic = "JOB-PROCESSOR")
@Component
@RequiredArgsConstructor
public class DefaultJobProcessor implements IJobProcessor {

    private final IJobProvider jobProvider;
    private final IJobSkillProvider jobSkillProvider;
    private final IJobCategoryProvider jobCategoryProvider;
    private final ISkillProvider skillProvider;
    private final IClientProfileProvider clientProfileProvider;

    @Override
    public Page<JpaJob> search(JobSearchCriteria criteria, Pageable pageable) {
        return jobProvider.search(criteria, pageable);
    }

    @Override
    public JpaJob getById(Long id) {
        return jobProvider.getByIdOrThrow(id);
    }

    @Override
    public JpaJob create(JobDto dto) {
        if (!clientProfileProvider.existsByUserId(dto.getClientUserId())) {
            throw new ResourceNotFound(
                    "Client profile not found. Create client profile first.");
        }
        validateBudget(dto.getBudgetMin(), dto.getBudgetMax());
        validateCurrency(dto.getCurrencyCode());

        var category = jobCategoryProvider.getByIdOrThrow(dto.getCategoryId());
        if (!Boolean.TRUE.equals(category.getIsActive())) {
            throw new DuplicateDataException("Job category is inactive: " + category.getName());
        }
        validateSkills(dto.getSkillIds());

        log.info("Creating job for client {} in category {}",
                dto.getClientUserId(), dto.getCategoryId());

        var job = JpaJob.builder()
                .clientUserId(dto.getClientUserId())
                .category(category)
                .title(dto.getTitle())
                .description(dto.getDescription())
                .budgetType(dto.getBudgetType())
                .budgetMin(dto.getBudgetMin())
                .budgetMax(dto.getBudgetMax())
                .currencyCode(dto.getCurrencyCode())
                .status(JobStatus.DRAFT)
                .deadline(dto.getDeadline())
                .build();
        var saved = jobProvider.save(job);

        saveJobSkills(saved, dto.getSkillIds());
        return saved;
    }

    @Override
    public JpaJob update(Long id, Long clientUserId, JobDto dto) {
        var existing = jobProvider.getByIdAndClientUserIdOrThrow(id, clientUserId);

        if (existing.getStatus() == JobStatus.COMPLETED
                || existing.getStatus() == JobStatus.CANCELLED) {
            throw new DuplicateDataException("Cannot update a " + existing.getStatus() + " job");
        }
        if (existing.getStatus() == JobStatus.IN_PROGRESS) {
            existing.setTitle(dto.getTitle());
            existing.setDescription(dto.getDescription());
            existing.setDeadline(dto.getDeadline());
            return jobProvider.save(existing);
        }

        validateBudget(dto.getBudgetMin(), dto.getBudgetMax());
        validateCurrency(dto.getCurrencyCode());

        var category = jobCategoryProvider.getByIdOrThrow(dto.getCategoryId());
        if (!Boolean.TRUE.equals(category.getIsActive())) {
            throw new ResourceNotFound("Job category is inactive: " + category.getName());
        }
        validateSkills(dto.getSkillIds());

        existing.setCategory(category);
        existing.setTitle(dto.getTitle());
        existing.setDescription(dto.getDescription());
        existing.setBudgetType(dto.getBudgetType());
        existing.setBudgetMin(dto.getBudgetMin());
        existing.setBudgetMax(dto.getBudgetMax());
        existing.setCurrencyCode(dto.getCurrencyCode());
        existing.setDeadline(dto.getDeadline());

        var saved = jobProvider.save(existing);

        jobSkillProvider.deleteAllByJobId(id);
        saveJobSkills(saved, dto.getSkillIds());

        return saved;
    }

    @Override
    public JpaJob publish(Long id, Long clientUserId) {
        var job = jobProvider.getByIdAndClientUserIdOrThrow(id, clientUserId);
        if (job.getStatus() != JobStatus.DRAFT) {
            throw new ResourceNotFound(
                    "Only DRAFT job can be published. Current: " + job.getStatus());
        }
        if (job.getTitle() == null || job.getDescription() == null
                || job.getBudgetMin() == null || job.getBudgetMax() == null) {
            throw new MissingFieldException("Job missing required fields");
        }
        if (jobSkillProvider.findByJobId(id).isEmpty()) {
            throw new MissingFieldException("Job must have at least 1 skill");
        }
        log.info("Publishing job {}", id);
        job.setStatus(JobStatus.OPEN);
        return jobProvider.save(job);
    }

    @Override
    public JpaJob close(Long id, Long clientUserId) {
        var job = jobProvider.getByIdAndClientUserIdOrThrow(id, clientUserId);
        if (job.getStatus() != JobStatus.OPEN) {
            throw new ResourceNotFound(
                    "Only OPEN job can be closed. Current: " + job.getStatus());
        }
        log.info("Closing job {}", id);
        job.setStatus(JobStatus.CLOSED);
        return jobProvider.save(job);
    }

    @Override
    public JpaJob cancel(Long id, Long clientUserId) {
        var job = jobProvider.getByIdAndClientUserIdOrThrow(id, clientUserId);
        if (job.getStatus() == JobStatus.COMPLETED
                || job.getStatus() == JobStatus.CANCELLED) {
            throw new ResourceNotFound("Cannot cancel a " + job.getStatus() + " job");
        }
        log.info("Cancelling job {}", id);
        job.setStatus(JobStatus.CANCELLED);
        return jobProvider.save(job);
    }

    @Override
    public JpaJob reopen(Long id, Long clientUserId) {
        var job = jobProvider.getByIdAndClientUserIdOrThrow(id, clientUserId);
        if (job.getStatus() != JobStatus.CLOSED) {
            throw new ResourceNotFound(
                    "Only CLOSED job can be reopened. Current: " + job.getStatus());
        }
        log.info("Reopening job {}", id);
        job.setStatus(JobStatus.OPEN);
        return jobProvider.save(job);
    }

    @Override
    public JpaJob start(Long id, Long clientUserId) {
        var job = jobProvider.getByIdAndClientUserIdOrThrow(id, clientUserId);
        if (job.getStatus() != JobStatus.OPEN) {
            throw new ResourceNotFound(
                    "Only OPEN job can be started. Current: " + job.getStatus());
        }
        log.info("Starting job {}", id);
        job.setStatus(JobStatus.IN_PROGRESS);
        return jobProvider.save(job);
    }

    @Override
    public JpaJob complete(Long id, Long clientUserId) {
        var job = jobProvider.getByIdAndClientUserIdOrThrow(id, clientUserId);
        if (job.getStatus() != JobStatus.IN_PROGRESS) {
            throw new ResourceNotFound(
                    "Only IN_PROGRESS job can be completed. Current: " + job.getStatus());
        }
        log.info("Completing job {}", id);
        job.setStatus(JobStatus.COMPLETED);
        return jobProvider.save(job);
    }

    @Override
    public void delete(Long id, Long clientUserId) {
        var job = jobProvider.getByIdAndClientUserIdOrThrow(id, clientUserId);
        if (job.getStatus() != JobStatus.DRAFT) {
            throw new ResourceNotFound(
                    "Only DRAFT job can be deleted. Current: " + job.getStatus());
        }
        log.info("Deleting job {}", id);
        jobProvider.delete(job);
    }

    // ==================== private helpers ====================

    private void saveJobSkills(JpaJob job, List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) return;
        var entities = skillIds.stream()
                .distinct()
                .map(skillId -> {
                    var skill = skillProvider.getByIdOrThrow(skillId);
                    if (!Boolean.TRUE.equals(skill.getIsActive())) {
                        throw new ResourceNotFound("Skill is inactive: " + skill.getName());
                    }
                    var id = JobSkillId.builder()
                            .jobId(job.getId())
                            .skillId(skillId)
                            .build();
                    return JpaJobSkill.builder()
                            .id(id)
                            .job(job)
                            .skill(skill)
                            .build();
                })
                .toList();
        jobSkillProvider.saveAll(entities);
    }

    private void validateBudget(BigDecimal min, BigDecimal max) {
        if (min == null || max == null) {
            throw new MissingFieldException("budgetMin and budgetMax are required");
        }
        if (min.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationFailedException("budgetMin must be > 0");
        }
        if (max.compareTo(min) < 0) {
            throw new ValidationFailedException("budgetMax must be >= budgetMin");
        }
    }

    private void validateCurrency(String currencyCode) {
        if (currencyCode == null || currencyCode.length() != 3) {
            throw new ValidationFailedException("currencyCode must be exactly 3 characters");
        }
    }

    private void validateSkills(List<Long> skillIds) {
        if (skillIds == null) return;
        if (new HashSet<>(skillIds).size() != skillIds.size()) {
            throw new DuplicateDataException("Duplicate skillIds in request");
        }
    }
}