package mtit.project.mini_upwork.service.mapper.submission;

import mtit.project.mini_upwork.repository.model.JpaSubmissionFile;
import mtit.project.mini_upwork.service.dto.submission.SubmissionFileResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SubmissionFileServiceMapper {
    SubmissionFileResponseDto toDto(JpaSubmissionFile entity);

    List<SubmissionFileResponseDto> toDtoList(List<JpaSubmissionFile> entities);
}
