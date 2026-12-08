package mtit.project.mini_upwork.service.mapper.user;

import mtit.project.mini_upwork.repository.model.JpaFreelancerProfile;
import mtit.project.mini_upwork.service.dto.user.FreelancerProfileDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FreelancerProfileServiceMapper {

    FreelancerProfileDto toInfoDto(JpaFreelancerProfile entity);

    List<FreelancerProfileDto> toInfoDtoList(List<JpaFreelancerProfile> entities);

    @Mapping(target = "id", ignore = true)
    JpaFreelancerProfile toEntity(FreelancerProfileDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    void updateEntity(@MappingTarget JpaFreelancerProfile entity, FreelancerProfileDto dto);
}