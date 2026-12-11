package mtit.project.mini_upwork.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.common.web.response.PageableObject;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.repository.model.enumeration.JobStatus;
import mtit.project.mini_upwork.repository.model.enumeration.Permission;
import mtit.project.mini_upwork.service.dto.job.JobDto;
import mtit.project.mini_upwork.service.dto.job.JobResponseDto;
import mtit.project.mini_upwork.service.dto.job.JobSearchCriteria;
import mtit.project.mini_upwork.service.mapper.job.JobServiceMapper;
import mtit.project.mini_upwork.service.processor.IJobProcessor;
import mtit.project.mini_upwork.service.provider.IJobSkillProvider;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;

@Slf4j(topic = "JOB-SERVICE")
@Service
@RequiredArgsConstructor
public class JobService {

    private static final EnumSet<JobStatus> PUBLIC_STATUSES = EnumSet.of(
            JobStatus.OPEN, JobStatus.IN_PROGRESS, JobStatus.COMPLETED,
            JobStatus.CLOSED, JobStatus.CANCELLED);

    private final IJobProcessor jobProcessor;
    private final IJobSkillProvider jobSkillProvider;
    private final JobServiceMapper jobServiceMapper;
    private final IEligibilityRoleValidator roleValidator;

    @Transactional(readOnly = true)
    public PageableObject<List<JobResponseDto>> search(JobSearchCriteria criteria, Pageable pageable) {
        if (criteria.getStatus() == null) {
            criteria.setStatus(JobStatus.OPEN);
        } else if (!PUBLIC_STATUSES.contains(criteria.getStatus())) {
            throw new IllegalStateException("Cannot search DRAFT jobs publicly");
        }
        var page = jobProcessor.search(criteria, pageable);
        var dtos = page.getContent().stream()
                .map(job -> jobServiceMapper.toInfoDto(
                        job, jobSkillProvider.findByJobId(job.getId())))
                .toList();
        return buildPageable(page, dtos);
    }

    @Transactional(readOnly = true)
    public PageableObject<List<JobResponseDto>> getMyJobs(Long userId, JobSearchCriteria criteria,
                                                          Pageable pageable) {
        roleValidator.validate(userId, Permission.JOB_VIEW);
        criteria.setClientUserId(userId);
        var page = jobProcessor.search(criteria, pageable);
        var dtos = page.getContent().stream()
                .map(job -> jobServiceMapper.toInfoDto(
                        job, jobSkillProvider.findByJobId(job.getId())))
                .toList();
        return buildPageable(page, dtos);
    }

    @Transactional(readOnly = true)
    public JobResponseDto getById(Long id, Long currentUserId) {
        var job = jobProcessor.getById(id);
        if (job.getStatus() == JobStatus.DRAFT
                && !job.getClientUserId().equals(currentUserId)) {
            throw new ResourceNotFound("Job not found: " + id);
        }
        return jobServiceMapper.toInfoDto(job, jobSkillProvider.findByJobId(id));
    }

    @Transactional
    public JobResponseDto create(Long userId, JobDto dto) {
        roleValidator.validate(userId, Permission.JOB_CREATE);
        dto.setClientUserId(userId);
        var job = jobProcessor.create(dto);
        return jobServiceMapper.toInfoDto(job, jobSkillProvider.findByJobId(job.getId()));
    }

    @Transactional
    public JobResponseDto update(Long userId, Long id, JobDto dto) {
        roleValidator.validate(userId, Permission.JOB_UPDATE);
        var job = jobProcessor.update(id, userId, dto);
        return jobServiceMapper.toInfoDto(job, jobSkillProvider.findByJobId(job.getId()));
    }

    @Transactional
    public JobResponseDto publish(Long userId, Long id) {
        roleValidator.validate(userId, Permission.JOB_PUBLISH);
        var job = jobProcessor.publish(id, userId);
        return jobServiceMapper.toInfoDto(job, jobSkillProvider.findByJobId(job.getId()));
    }

    @Transactional
    public JobResponseDto close(Long userId, Long id) {
        roleValidator.validate(userId, Permission.JOB_CLOSE);
        var job = jobProcessor.close(id, userId);
        return jobServiceMapper.toInfoDto(job, jobSkillProvider.findByJobId(job.getId()));
    }

    @Transactional
    public JobResponseDto cancel(Long userId, Long id) {
        roleValidator.validate(userId, Permission.JOB_CLOSE);
        var job = jobProcessor.cancel(id, userId);
        return jobServiceMapper.toInfoDto(job, jobSkillProvider.findByJobId(job.getId()));
    }

    @Transactional
    public JobResponseDto reopen(Long userId, Long id) {
        roleValidator.validate(userId, Permission.JOB_REOPEN);
        var job = jobProcessor.reopen(id, userId);
        return jobServiceMapper.toInfoDto(job, jobSkillProvider.findByJobId(job.getId()));
    }

    @Transactional
    public JobResponseDto start(Long userId, Long id) {
        roleValidator.validate(userId, Permission.JOB_UPDATE);
        var job = jobProcessor.start(id, userId);
        return jobServiceMapper.toInfoDto(job, jobSkillProvider.findByJobId(job.getId()));
    }

    @Transactional
    public JobResponseDto complete(Long userId, Long id) {
        roleValidator.validate(userId, Permission.JOB_UPDATE);
        var job = jobProcessor.complete(id, userId);
        return jobServiceMapper.toInfoDto(job, jobSkillProvider.findByJobId(job.getId()));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        roleValidator.validate(userId, Permission.JOB_DELETE);
        jobProcessor.delete(id, userId);
    }

    private PageableObject<List<JobResponseDto>> buildPageable(Page<?> page, List<JobResponseDto> content) {
        return PageableObject.<List<JobResponseDto>>builder()
                .content(content)
                .totalElements(page.getTotalElements())
                .totalPage(page.getTotalPages())
                .currentPage(page.getNumber())
                .build();
    }
}