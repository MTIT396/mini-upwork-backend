package mtit.project.mini_upwork.controller.dto.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class SignUpResponse {
    private String username;
    private String email;
    private Boolean active;
}
