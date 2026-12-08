package mtit.project.mini_upwork.service.mapper.skill;

import mtit.project.mini_upwork.repository.model.JpaSkill;
import mtit.project.mini_upwork.service.dto.skill.SkillDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SkillServiceMapper {

    SkillDto toInfoDto(JpaSkill entity);

    List<SkillDto> toInfoDtoList(List<JpaSkill> entities);

    @Mapping(target = "id", ignore = true)
    JpaSkill toEntity(SkillDto dto);
}