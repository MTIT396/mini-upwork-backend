package mtit.project.mini_upwork.controller.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import mtit.project.mini_upwork.repository.model.enumeration.Gender;
import java.time.LocalDate;



@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserRequest {
    private String name;
    private Gender gender;
    private LocalDate birth;
}
