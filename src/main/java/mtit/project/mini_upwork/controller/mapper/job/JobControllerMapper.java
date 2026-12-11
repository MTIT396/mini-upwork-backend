package mtit.project.mini_upwork.controller.mapper.job;

import mtit.project.mini_upwork.controller.dto.job.CreateJobRequest;
import mtit.project.mini_upwork.controller.dto.job.JobResponse;
import mtit.project.mini_upwork.controller.dto.job.UpdateJobRequest;
import mtit.project.mini_upwork.service.dto.job.JobDto;
import mtit.project.mini_upwork.service.dto.job.JobResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface JobControllerMapper {

    JobResponse toDomain(JobResponseDto dto);

    List<JobResponse> toDomainList(List<JobResponseDto> dtos);

    List<JobResponse.JobSkillItem> toSkillItems(List<JobResponseDto.JobSkillDto> skills);

    @Mapping(target = "clientUserId", ignore = true)
    JobDto toDto(CreateJobRequest request);

    @Mapping(target = "clientUserId", ignore = true)
    JobDto toDto(UpdateJobRequest request);
}