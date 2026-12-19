package mtit.project.mini_upwork.service.mapper.submission;

import mtit.project.mini_upwork.repository.model.JpaSubmission;
import mtit.project.mini_upwork.service.dto.submission.SubmissionResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SubmissionServiceMapper {
    SubmissionResponseDto toDto(JpaSubmission entity);

    List<SubmissionResponseDto> toDtoList(List<JpaSubmission> entities);
}
