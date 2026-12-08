package mtit.project.mini_upwork.controller.mapper.user;

import mtit.project.mini_upwork.controller.dto.user.freelancer.FreelancerProfileRequest;
import mtit.project.mini_upwork.controller.dto.user.freelancer.FreelancerProfileResponse;
import mtit.project.mini_upwork.controller.dto.user.freelancer.UpdateFreelancerProfileRequest;
import mtit.project.mini_upwork.service.dto.user.FreelancerProfileDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FreelancerProfileControllerMapper {

    FreelancerProfileResponse toDomain(FreelancerProfileDto dto);

    List<FreelancerProfileResponse> toDomainList(List<FreelancerProfileDto> dtos);

    @Mapping(target = "userId", ignore = true)
    FreelancerProfileDto toDto(FreelancerProfileRequest request);

    @Mapping(target = "userId", ignore = true)
    FreelancerProfileDto toDto(UpdateFreelancerProfileRequest request);
}