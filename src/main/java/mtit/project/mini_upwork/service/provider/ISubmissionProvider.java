package mtit.project.mini_upwork.service.provider;

import mtit.project.mini_upwork.repository.model.*;
import org.springframework.data.domain.*;

import java.util.Optional;

public interface ISubmissionProvider {
    JpaContract getContract(Long id);

    JpaContract lockContract(Long id);

    Long getMilestoneContractId(Long id);

    JpaMilestone getMilestone(Long id);

    Long getSubmissionContractId(Long id);

    JpaSubmission getByIdOrThrow(Long id);

    Optional<JpaSubmission> latest(Long milestoneId);

    Page<JpaSubmission> history(Long milestoneId, Pageable pageable);

    JpaSubmission save(JpaSubmission submission);

    void saveMilestone(JpaMilestone milestone);
}
