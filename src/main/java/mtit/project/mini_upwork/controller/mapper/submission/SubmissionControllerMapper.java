package mtit.project.mini_upwork.controller.mapper.submission;

import mtit.project.mini_upwork.controller.dto.submission.*;
import mtit.project.mini_upwork.service.dto.submission.*;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SubmissionControllerMapper {
    SubmissionDto toDto(CreateSubmissionRequest request);

    SubmissionReviewDto toDto(RequestRevisionRequest request);

    SubmissionResponse toDomain(SubmissionResponseDto dto);

    List<SubmissionResponse> toDomainList(List<SubmissionResponseDto> dtos);
}
