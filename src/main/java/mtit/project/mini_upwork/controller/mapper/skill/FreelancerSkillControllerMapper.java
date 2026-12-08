package mtit.project.mini_upwork.controller.mapper.skill;

import mtit.project.mini_upwork.controller.dto.skill.AddFreelancerSkillRequest;
import mtit.project.mini_upwork.controller.dto.skill.FreelancerSkillResponse;
import mtit.project.mini_upwork.controller.dto.skill.UpdateFreelancerSkillRequest;
import mtit.project.mini_upwork.service.dto.skill.FreelancerSkillDto;
import mtit.project.mini_upwork.service.dto.skill.FreelancerSkillResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FreelancerSkillControllerMapper {

    FreelancerSkillResponse toDomain(FreelancerSkillResponseDto dto);

    List<FreelancerSkillResponse> toDomainList(List<FreelancerSkillResponseDto> dtos);

    @Mapping(target = "freelancerUserId", ignore = true)
    FreelancerSkillDto toDto(AddFreelancerSkillRequest request);

    @Mapping(target = "freelancerUserId", ignore = true)
    @Mapping(target = "skillId", ignore = true)
    FreelancerSkillDto toDto(UpdateFreelancerSkillRequest request);
}