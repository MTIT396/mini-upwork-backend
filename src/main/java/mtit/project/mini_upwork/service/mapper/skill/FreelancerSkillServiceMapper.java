package mtit.project.mini_upwork.service.mapper.skill;

import mtit.project.mini_upwork.repository.model.JpaFreelancerSkill;
import mtit.project.mini_upwork.service.dto.skill.FreelancerSkillResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FreelancerSkillServiceMapper {

    @Mapping(target = "skillId", source = "entity.id.skillId")
    @Mapping(target = "skillName", source = "entity.skill.name")
    @Mapping(target = "skillActive", source = "entity.skill.isActive")
    FreelancerSkillResponseDto toDto(JpaFreelancerSkill entity);

    List<FreelancerSkillResponseDto> toDtoList(List<JpaFreelancerSkill> entities);
}