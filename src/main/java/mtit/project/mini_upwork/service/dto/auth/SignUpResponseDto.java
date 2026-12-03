package mtit.project.mini_upwork.service.dto.auth;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class SignUpResponseDto {
    private String username;
    private String email;
    private Boolean active;
}
