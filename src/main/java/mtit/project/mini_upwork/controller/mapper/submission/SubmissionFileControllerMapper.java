package mtit.project.mini_upwork.controller.mapper.submission;

import mtit.project.mini_upwork.controller.dto.submission.SubmissionFileResponse;
import mtit.project.mini_upwork.service.dto.submission.SubmissionFileResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SubmissionFileControllerMapper {
    SubmissionFileResponse toDomain(SubmissionFileResponseDto dto);

    List<SubmissionFileResponse> toDomainList(List<SubmissionFileResponseDto> dtos);
}
