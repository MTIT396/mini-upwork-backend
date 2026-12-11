package mtit.project.mini_upwork.service.processor;

import mtit.project.mini_upwork.repository.model.JpaJob;
import mtit.project.mini_upwork.service.dto.job.JobDto;
import mtit.project.mini_upwork.service.dto.job.JobSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IJobProcessor {
    Page<JpaJob> search(JobSearchCriteria criteria, Pageable pageable);

    JpaJob getById(Long id);

    JpaJob create(JobDto dto);

    JpaJob update(Long id, Long clientUserId, JobDto dto);

    JpaJob publish(Long id, Long clientUserId);

    JpaJob close(Long id, Long clientUserId);

    JpaJob cancel(Long id, Long clientUserId);

    JpaJob reopen(Long id, Long clientUserId);

    JpaJob start(Long id, Long clientUserId);

    JpaJob complete(Long id, Long clientUserId);

    void delete(Long id, Long clientUserId);
}