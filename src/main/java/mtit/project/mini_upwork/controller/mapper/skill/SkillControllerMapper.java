package mtit.project.mini_upwork.controller.mapper.skill;

import mtit.project.mini_upwork.controller.dto.skill.CreateSkillRequest;
import mtit.project.mini_upwork.controller.dto.skill.SkillResponse;
import mtit.project.mini_upwork.controller.dto.skill.UpdateSkillRequest;
import mtit.project.mini_upwork.service.dto.skill.SkillDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SkillControllerMapper {

    SkillResponse toDomain(SkillDto dto);

    List<SkillResponse> toDomainList(List<SkillDto> dtos);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    SkillDto toDto(CreateSkillRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    SkillDto toDto(UpdateSkillRequest request);
}