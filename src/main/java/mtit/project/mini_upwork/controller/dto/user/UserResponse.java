package mtit.project.mini_upwork.controller.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import mtit.project.mini_upwork.repository.enumeration.Gender;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private Gender gender;
    private String name;
    private LocalDateTime birth;
    private Boolean active;
}
