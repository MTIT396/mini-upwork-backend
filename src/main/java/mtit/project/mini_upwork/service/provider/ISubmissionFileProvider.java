package mtit.project.mini_upwork.service.provider;

import mtit.project.mini_upwork.repository.model.JpaSubmissionFile;

import java.util.List;

public interface ISubmissionFileProvider {
    JpaSubmissionFile save(JpaSubmissionFile file);

    JpaSubmissionFile getByIdAndSubmissionIdOrThrow(Long fileId, Long submissionId);

    List<JpaSubmissionFile> findBySubmissionId(Long submissionId);

    void delete(JpaSubmissionFile file);
}
