package mtit.project.mini_upwork.service.processor;

import mtit.project.mini_upwork.repository.model.JpaSubmission;
import mtit.project.mini_upwork.service.dto.submission.*;
import org.springframework.data.domain.*;

public interface ISubmissionProcessor {
    JpaSubmission create(Long userId, Long milestoneId, SubmissionDto dto);

    Page<JpaSubmission> history(Long userId, Long milestoneId, Pageable pageable);

    JpaSubmission getById(Long userId, Long id);

    JpaSubmission approve(Long userId, Long id);

    JpaSubmission requestRevision(Long userId, Long id, SubmissionReviewDto dto);

    JpaSubmission requireEditable(Long userId, Long id);
}
