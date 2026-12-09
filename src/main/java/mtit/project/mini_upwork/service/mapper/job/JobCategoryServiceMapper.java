package mtit.project.mini_upwork.service.mapper.job;

import mtit.project.mini_upwork.repository.model.JpaJobCategory;
import mtit.project.mini_upwork.service.dto.job.JobCategoryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface JobCategoryServiceMapper {

    JobCategoryDto toDto(JpaJobCategory entity);

    List<JobCategoryDto> toDtoList(List<JpaJobCategory> entities);

    @Mapping(target = "id", ignore = true)
    JpaJobCategory toEntity(JobCategoryDto dto);
}