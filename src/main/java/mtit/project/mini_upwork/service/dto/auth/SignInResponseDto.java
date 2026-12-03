package mtit.project.mini_upwork.service.dto.auth;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SignInResponseDto {
    private Long id;
    private String username;
    private String email;
    private boolean active;
    private String accessToken;
}
