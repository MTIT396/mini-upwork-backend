package mtit.project.mini_upwork.service.provider;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface ISubmissionFileStorageProvider {
    long store(Long fileId, MultipartFile file);

    Resource load(Long fileId);

    void delete(Long fileId);
}
