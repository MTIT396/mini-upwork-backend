package mtit.project.mini_upwork.service.provider.internal.submission;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.repository.JpaSubmissionFileRepository;
import mtit.project.mini_upwork.repository.model.JpaSubmissionFile;
import mtit.project.mini_upwork.service.provider.ISubmissionFileProvider;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultSubmissionFileProvider implements ISubmissionFileProvider {
    private final JpaSubmissionFileRepository repository;

    @Override
    public JpaSubmissionFile save(JpaSubmissionFile file) {
        return repository.saveAndFlush(file);
    }

    @Override
    public JpaSubmissionFile getByIdAndSubmissionIdOrThrow(Long fileId, Long submissionId) {
        return repository.findByIdAndSubmissionId(fileId, submissionId)
                .orElseThrow(() -> new ResourceNotFound("Submission file not found: " + fileId));
    }

    @Override
    public List<JpaSubmissionFile> findBySubmissionId(Long submissionId) {
        return repository.findBySubmissionIdOrderByCreatedAtAscIdAsc(submissionId);
    }

    @Override
    public void delete(JpaSubmissionFile file) {
        repository.delete(file);
    }
}
