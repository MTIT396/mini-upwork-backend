package mtit.project.mini_upwork.service.dto.submission;

import org.springframework.core.io.Resource;

public record SubmissionFileDownloadDto(String fileName, Resource resource) {
}
