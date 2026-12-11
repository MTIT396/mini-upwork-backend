package mtit.project.mini_upwork.service.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import mtit.project.mini_upwork.repository.model.enumeration.Gender;

import java.io.Serializable;
import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto implements Serializable {
    private Long id;
    private String email;
    private String username;
    private String password;
    private String name;
    private Gender gender;
    private LocalDateTime birth;
    private Boolean active;
}