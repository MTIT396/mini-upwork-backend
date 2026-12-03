package mtit.project.mini_upwork.controller.mapper.auth;

import mtit.project.mini_upwork.controller.dto.auth.*;
import mtit.project.mini_upwork.service.dto.auth.*;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthControllerMapper {
    SignUpRequestDto toDto(SignUpRequest request);

    SignUpResponse toDomain(SignUpResponseDto response);

    SignInRequestDto toDto(SignInRequest request);

    SignInResponse toDomain(SignInResponseDto response);

    VerifyAccountResponse toDomain(VerifyAccountDto request);

}
