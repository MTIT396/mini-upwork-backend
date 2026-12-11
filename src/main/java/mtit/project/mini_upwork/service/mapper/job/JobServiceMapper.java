package mtit.project.mini_upwork.service.mapper.job;

import mtit.project.mini_upwork.repository.model.JpaJob;
import mtit.project.mini_upwork.repository.model.JpaJobSkill;
import mtit.project.mini_upwork.service.dto.job.JobResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface JobServiceMapper {

    @Mapping(target = "categoryId", source = "job.category.id")
    @Mapping(target = "categoryName", source = "job.category.name")
    @Mapping(target = "skills", source = "jobSkills")
    JobResponseDto toInfoDto(JpaJob job, List<JpaJobSkill> jobSkills);

    List<JobResponseDto> toInfoDtoList(List<JpaJob> jobs);

    @Mapping(target = "skillId", source = "skill.id")
    @Mapping(target = "skillName", source = "skill.name")
    JobResponseDto.JobSkillDto toSkillDto(JpaJobSkill jobSkill);
}