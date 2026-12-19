package mtit.project.mini_upwork.service.processor.internal.submission;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.exception.ValidationFailedException;
import mtit.project.mini_upwork.repository.model.JpaSubmissionFile;
import mtit.project.mini_upwork.service.dto.submission.SubmissionFileDownloadDto;
import mtit.project.mini_upwork.service.processor.*;
import mtit.project.mini_upwork.service.provider.*;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultSubmissionFileProcessor implements ISubmissionFileProcessor {
    private final ISubmissionProcessor submissions;
    private final ISubmissionFileProvider files;
    private final ISubmissionFileStorageProvider storage;

    @Override
    public JpaSubmissionFile upload(Long userId, Long submissionId, MultipartFile upload) {
        submissions.requireEditable(userId, submissionId);
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("File upload requires a transaction");
        }
        if (upload == null || upload.isEmpty()) throw new ValidationFailedException("File is required");
        var name = upload.getOriginalFilename();
        if (name == null || name.isBlank() || name.length() > 255 || name.contains("/")
                || name.indexOf(92) >= 0 || name.chars().anyMatch(Character::isISOControl)) {
            throw new ValidationFailedException("Invalid file name");
        }
        var type = upload.getContentType();
        if (type == null) type = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        if (type.length() > 100 || type.chars().anyMatch(Character::isISOControl))
            throw new ValidationFailedException("Invalid file type");
        try {
            MediaType.parseMediaType(type);
        } catch (IllegalArgumentException e) {
            throw new ValidationFailedException("Invalid file type");
        }
        var file = files.save(JpaSubmissionFile.builder().submissionId(submissionId).fileName(name)
                .fileType(type).fileSize(upload.getSize()).fileUrl("pending").build());
        file.setFileSize(storage.store(file.getId(), upload));
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) cleanup(file.getId());
            }
        });

        file.setFileUrl("/api/v1/submissions/" + submissionId + "/files/" + file.getId() + "/download");
        return files.save(file);
    }

    @Override
    public List<JpaSubmissionFile> list(Long userId, Long submissionId) {
        submissions.getById(userId, submissionId);
        return files.findBySubmissionId(submissionId);
    }

    @Override
    public void delete(Long userId, Long submissionId, Long fileId) {
        submissions.requireEditable(userId, submissionId);
        if (!TransactionSynchronizationManager.isSynchronizationActive())
            throw new IllegalStateException("File delete requires a transaction");
        var file = files.getByIdAndSubmissionIdOrThrow(fileId, submissionId);
        files.delete(file);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                cleanup(fileId);
            }
        });
    }

    @Override
    public SubmissionFileDownloadDto download(Long userId, Long submissionId, Long fileId) {
        submissions.getById(userId, submissionId);
        var file = files.getByIdAndSubmissionIdOrThrow(fileId, submissionId);
        return new SubmissionFileDownloadDto(file.getFileName(), storage.load(fileId));
    }

    private void cleanup(Long fileId) {
        try {
            storage.delete(fileId);
        } catch (RuntimeException e) {
            log.error("Could not clean up submission file {}", fileId, e);
        }
    }
}


