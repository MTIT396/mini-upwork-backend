package mtit.project.mini_upwork.service;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.response.PageableObject;
import mtit.project.mini_upwork.repository.model.enumeration.Permission;
import mtit.project.mini_upwork.service.dto.submission.*;
import mtit.project.mini_upwork.service.mapper.submission.SubmissionServiceMapper;
import mtit.project.mini_upwork.service.processor.ISubmissionProcessor;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubmissionService {
    private final ISubmissionProcessor processor;
    private final IEligibilityRoleValidator roleValidator;
    private final SubmissionServiceMapper mapper;

    @Transactional
    public SubmissionResponseDto create(Long userId, Long milestoneId, SubmissionDto dto) {
        roleValidator.validate(userId, Permission.SUBMISSION_CREATE);
        return mapper.toDto(processor.create(userId, milestoneId, dto));
    }

    @Transactional(readOnly = true)
    public PageableObject<List<SubmissionResponseDto>> history(Long userId, Long milestoneId, Pageable pageable) {
        roleValidator.validate(userId, Permission.SUBMISSION_VIEW);
        var page = processor.history(userId, milestoneId, pageable);
        return PageableObject.<List<SubmissionResponseDto>>builder().content(mapper.toDtoList(page.getContent()))
                .currentPage(page.getNumber()).totalPage(page.getTotalPages()).totalElements(page.getTotalElements()).build();
    }

    @Transactional(readOnly = true)
    public SubmissionResponseDto getById(Long userId, Long id) {
        roleValidator.validate(userId, Permission.SUBMISSION_VIEW);
        return mapper.toDto(processor.getById(userId, id));
    }

    @Transactional
    public SubmissionResponseDto approve(Long userId, Long id) {
        roleValidator.validate(userId, Permission.SUBMISSION_APPROVE);
        return mapper.toDto(processor.approve(userId, id));
    }

    @Transactional
    public SubmissionResponseDto requestRevision(Long userId, Long id, SubmissionReviewDto dto) {
        roleValidator.validate(userId, Permission.SUBMISSION_REQUEST_REVISION);
        return mapper.toDto(processor.requestRevision(userId, id, dto));
    }
}
