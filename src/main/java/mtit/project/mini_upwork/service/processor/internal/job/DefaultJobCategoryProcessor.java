package mtit.project.mini_upwork.service.processor.internal.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.exception.DuplicateDataException;
import mtit.project.mini_upwork.repository.model.JpaJobCategory;
import mtit.project.mini_upwork.service.dto.job.JobCategoryDto;
import mtit.project.mini_upwork.service.mapper.job.JobCategoryServiceMapper;
import mtit.project.mini_upwork.service.processor.IJobCategoryProcessor;
import mtit.project.mini_upwork.service.provider.IJobCategoryProvider;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j(topic = "JOB-CATEGORY-PROCESSOR")
@Component
@RequiredArgsConstructor
public class DefaultJobCategoryProcessor implements IJobCategoryProcessor {

    private final IJobCategoryProvider jobCategoryProvider;
    private final JobCategoryServiceMapper jobCategoryServiceMapper;

    @Override
    public List<JpaJobCategory> getAllActive() {
        return jobCategoryProvider.findAllActive();
    }

    @Override
    public List<JpaJobCategory> getAll() {
        return jobCategoryProvider.findAll();
    }

    @Override
    public JpaJobCategory getById(Long id) {
        return jobCategoryProvider.getByIdOrThrow(id);
    }

    @Override
    public JpaJobCategory create(JobCategoryDto dto) {
        if (jobCategoryProvider.existsByName(dto.getName())) {
            throw new DuplicateDataException("Job category already exists: " + dto.getName());
        }
        log.info("Creating job category {}", dto.getName());
        var entity = jobCategoryServiceMapper.toEntity(dto);
        entity.setIsActive(true);
        return jobCategoryProvider.save(entity);
    }

    @Override
    public JpaJobCategory update(Long id, JobCategoryDto dto) {
        var existing = jobCategoryProvider.getByIdOrThrow(id);
        if (!existing.getName().equals(dto.getName())
                && jobCategoryProvider.existsByName(dto.getName())) {
            throw new DuplicateDataException("Job category name already exists: " + dto.getName());
        }
        log.info("Updating job category {}", id);
        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        return jobCategoryProvider.save(existing);
    }

    @Override
    public JpaJobCategory updateStatus(Long id, Boolean isActive) {
        var existing = jobCategoryProvider.getByIdOrThrow(id);
        log.info("Updating job category {} status to {}", id, isActive);
        existing.setIsActive(isActive);
        return jobCategoryProvider.save(existing);
    }
}