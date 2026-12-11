package mtit.project.mini_upwork.service.processor;

import mtit.project.mini_upwork.repository.model.JpaUser;
import jakarta.mail.MessagingException;
import mtit.project.mini_upwork.service.dto.auth.SignInRequestDto;
import mtit.project.mini_upwork.service.dto.auth.SignInResponseDto;
import mtit.project.mini_upwork.service.dto.auth.SignUpRequestDto;
import mtit.project.mini_upwork.service.dto.auth.VerifyAccountDto;
import mtit.project.mini_upwork.service.dto.user.UserDto;

public interface IAuthProcessor {
    JpaUser createNewUser(SignUpRequestDto request) throws MessagingException;

    SignInResponseDto signIn(SignInRequestDto request, UserDto user);

    VerifyAccountDto active(String username);
}