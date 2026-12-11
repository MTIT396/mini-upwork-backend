package mtit.project.mini_upwork.controller.mapper.job;

import mtit.project.mini_upwork.controller.dto.job.CreateJobCategoryRequest;
import mtit.project.mini_upwork.controller.dto.job.JobCategoryResponse;
import mtit.project.mini_upwork.controller.dto.job.UpdateJobCategoryRequest;
import mtit.project.mini_upwork.service.dto.job.JobCategoryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface JobCategoryControllerMapper {

    JobCategoryResponse toDomain(JobCategoryDto dto);

    List<JobCategoryResponse> toDomainList(List<JobCategoryDto> dtos);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    JobCategoryDto toDto(CreateJobCategoryRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    JobCategoryDto toDto(UpdateJobCategoryRequest request);
}