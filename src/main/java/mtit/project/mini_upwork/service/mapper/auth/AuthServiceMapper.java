package mtit.project.mini_upwork.service.mapper.auth;

import mtit.project.mini_upwork.service.dto.user.UserDto;
import org.mapstruct.Mapper;
import mtit.project.mini_upwork.service.dto.auth.SignUpResponseDto;

@Mapper(componentModel = "spring")
public interface AuthServiceMapper {
    SignUpResponseDto toDto(UserDto request);
}
