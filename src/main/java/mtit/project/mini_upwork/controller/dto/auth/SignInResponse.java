package mtit.project.mini_upwork.controller.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SignInResponse {
    private Long id;
    private String username;
    private String email;
    private boolean active;
    @JsonProperty("access_token")
    private String accessToken;
}
