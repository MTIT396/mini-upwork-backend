package mtit.project.mini_upwork.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.repository.model.enumeration.Permission;
import mtit.project.mini_upwork.service.dto.job.JobCategoryDto;
import mtit.project.mini_upwork.service.mapper.job.JobCategoryServiceMapper;
import mtit.project.mini_upwork.service.processor.IJobCategoryProcessor;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j(topic = "JOB-CATEGORY-SERVICE")
@Service
@RequiredArgsConstructor
public class JobCategoryService {

    private final IJobCategoryProcessor jobCategoryProcessor;
    private final JobCategoryServiceMapper jobCategoryServiceMapper;
    private final IEligibilityRoleValidator roleValidator;

    @Transactional(readOnly = true)
    public List<JobCategoryDto> getAllActive() {
        return jobCategoryServiceMapper.toDtoList(jobCategoryProcessor.getAllActive());
    }

    @Transactional(readOnly = true)
    public List<JobCategoryDto> getAll(Long userId) {
        roleValidator.validate(userId, Permission.JOB_VIEW);
        return jobCategoryServiceMapper.toDtoList(jobCategoryProcessor.getAll());
    }

    @Transactional(readOnly = true)
    public JobCategoryDto getById(Long id) {
        return jobCategoryServiceMapper.toDto(jobCategoryProcessor.getById(id));
    }

    @Transactional
    public JobCategoryDto create(Long userId, JobCategoryDto dto) {
        roleValidator.validate(userId, Permission.JOB_CREATE);
        var entity = jobCategoryProcessor.create(dto);
        return jobCategoryServiceMapper.toDto(entity);
    }

    @Transactional
    public JobCategoryDto update(Long userId, Long id, JobCategoryDto dto) {
        roleValidator.validate(userId, Permission.JOB_UPDATE);
        var entity = jobCategoryProcessor.update(id, dto);
        return jobCategoryServiceMapper.toDto(entity);
    }

    @Transactional
    public JobCategoryDto updateStatus(Long userId, Long id, Boolean isActive) {
        roleValidator.validate(userId, Permission.JOB_UPDATE);
        var entity = jobCategoryProcessor.updateStatus(id, isActive);
        return jobCategoryServiceMapper.toDto(entity);
    }
}