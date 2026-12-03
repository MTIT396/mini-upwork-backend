package mtit.project.mini_upwork.service.mapper.user;

import mtit.project.mini_upwork.common.web.response.PageableObject;
import mtit.project.mini_upwork.controller.dto.user.UserResponse;
import mtit.project.mini_upwork.repository.model.JpaUser;
import mtit.project.mini_upwork.service.dto.user.UserDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserServiceMapper {
    UserServiceMapper INSTANCE = Mappers.getMapper(UserServiceMapper.class);

    JpaUser toJpa(UserDto request);

    UserDto toDto(JpaUser request);

    default List<UserDto> toDto(List<JpaUser> request) {
        if (request.isEmpty()) {
            return Collections.emptyList();
        }
        return request.stream()
                .map(this::toDto)
                .toList();
    }

    default UserDto merge(UserDto target, UserDto source) {
        if (StringUtils.hasText(source.getName())) {
            target.setName(source.getName());
        }
        if (source.getGender() != null) {
            target.setGender(source.getGender());
        }
        if (source.getBirth() != null) {
            target.setBirth(source.getBirth());
        }

        return target;
    }

}
