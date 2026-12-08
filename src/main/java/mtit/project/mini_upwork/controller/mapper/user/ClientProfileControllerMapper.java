package mtit.project.mini_upwork.controller.mapper.user;

import mtit.project.mini_upwork.controller.dto.user.client.ClientProfileResponse;
import mtit.project.mini_upwork.controller.dto.user.client.ClientProfileRequest;
import mtit.project.mini_upwork.controller.dto.user.client.UpdateClientProfileRequest;
import mtit.project.mini_upwork.service.dto.user.ClientProfileDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientProfileControllerMapper {

    // service.dto -> controller.dto
    ClientProfileResponse toDomain(ClientProfileDto dto);

    List<ClientProfileResponse> toResponseList(List<ClientProfileDto> dtos);

    // controller.dto (create) -> service.dto
    // userId do service tự gán từ auth, không map từ request
    @Mapping(target = "userId", ignore = true)
    ClientProfileDto toDto(ClientProfileRequest request);

    @Mapping(target = "userId", ignore = true)
    ClientProfileDto toDto(UpdateClientProfileRequest request);
}