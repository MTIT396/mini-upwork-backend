package mtit.project.mini_upwork.service.processor;

import mtit.project.mini_upwork.repository.model.JpaJobCategory;
import mtit.project.mini_upwork.service.dto.job.JobCategoryDto;

import java.util.List;

public interface IJobCategoryProcessor {
    List<JpaJobCategory> getAllActive();

    List<JpaJobCategory> getAll();

    JpaJobCategory getById(Long id);

    JpaJobCategory create(JobCategoryDto dto);

    JpaJobCategory update(Long id, JobCategoryDto dto);

    JpaJobCategory updateStatus(Long id, Boolean isActive);
}