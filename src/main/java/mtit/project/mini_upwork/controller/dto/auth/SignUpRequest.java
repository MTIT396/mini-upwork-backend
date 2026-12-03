package mtit.project.mini_upwork.controller.dto.auth;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import mtit.project.mini_upwork.common.annotation.email.ValidateEmail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignUpRequest {
    @NotNull
    @NotBlank
    private String username;

    @NotNull
    @NotBlank
    private String password;

    @ValidateEmail
    @NotNull
    @NotBlank
    private String email;
}
