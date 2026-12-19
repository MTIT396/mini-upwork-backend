package mtit.project.mini_upwork.service;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.repository.model.enumeration.Permission;
import mtit.project.mini_upwork.service.dto.submission.*;
import mtit.project.mini_upwork.service.mapper.submission.SubmissionFileServiceMapper;
import mtit.project.mini_upwork.service.processor.ISubmissionFileProcessor;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubmissionFileService {
    private final ISubmissionFileProcessor processor;
    private final IEligibilityRoleValidator roleValidator;
    private final SubmissionFileServiceMapper mapper;

    @Transactional
    public SubmissionFileResponseDto upload(Long userId, Long submissionId, MultipartFile file) {
        roleValidator.validate(userId, Permission.SUBMISSION_UPDATE);
        return mapper.toDto(processor.upload(userId, submissionId, file));
    }

    @Transactional(readOnly = true)
    public List<SubmissionFileResponseDto> list(Long userId, Long submissionId) {
        roleValidator.validate(userId, Permission.SUBMISSION_VIEW);
        return mapper.toDtoList(processor.list(userId, submissionId));
    }

    @Transactional
    public void delete(Long userId, Long submissionId, Long fileId) {
        roleValidator.validate(userId, Permission.SUBMISSION_UPDATE);
        processor.delete(userId, submissionId, fileId);
    }

    @Transactional(readOnly = true)
    public SubmissionFileDownloadDto download(Long userId, Long submissionId, Long fileId) {
        roleValidator.validate(userId, Permission.SUBMISSION_VIEW);
        return processor.download(userId, submissionId, fileId);
    }
}
