package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.JpaSubmissionFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JpaSubmissionFileRepository extends JpaRepository<JpaSubmissionFile, Long> {
    List<JpaSubmissionFile> findBySubmissionIdOrderByCreatedAtAscIdAsc(Long submissionId);

    Optional<JpaSubmissionFile> findByIdAndSubmissionId(Long id, Long submissionId);
}
