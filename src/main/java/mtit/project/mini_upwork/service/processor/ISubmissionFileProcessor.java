package mtit.project.mini_upwork.service.processor;

import mtit.project.mini_upwork.repository.model.JpaSubmissionFile;
import mtit.project.mini_upwork.service.dto.submission.SubmissionFileDownloadDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ISubmissionFileProcessor {
    JpaSubmissionFile upload(Long userId, Long submissionId, MultipartFile file);

    List<JpaSubmissionFile> list(Long userId, Long submissionId);

    void delete(Long userId, Long submissionId, Long fileId);

    SubmissionFileDownloadDto download(Long userId, Long submissionId, Long fileId);
}
