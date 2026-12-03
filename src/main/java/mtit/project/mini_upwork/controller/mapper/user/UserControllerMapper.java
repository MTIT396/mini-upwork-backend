package mtit.project.mini_upwork.controller.mapper.user;

import mtit.project.mini_upwork.common.web.response.PageableObject;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import mtit.project.mini_upwork.controller.dto.user.UpdateUserRequest;
import mtit.project.mini_upwork.controller.dto.user.UserResponse;
import mtit.project.mini_upwork.service.dto.user.UserDto;

import java.util.List;


@Mapper(componentModel = "spring")
public interface UserControllerMapper {

    UserResponse toDomain(UserDto request);

    List<UserResponse> toDomainList(List<UserDto> dtos);

    @Mapping(target = "username", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "active", ignore = true)
    UserDto toDto(UpdateUserRequest request);

    default PageableObject<List<UserResponse>> toDomainPageable(PageableObject<List<UserDto>> dtoPage) {
        if (dtoPage == null) return null;
        List<UserResponse> responseList = toDomainList(dtoPage.getContent());
        return PageableObject.<List<UserResponse>>builder()
                .content(responseList)
                .totalElements(dtoPage.getTotalElements())
                .totalPage(dtoPage.getTotalPage())
                .currentPage(dtoPage.getCurrentPage())
                .build();
    }

}
