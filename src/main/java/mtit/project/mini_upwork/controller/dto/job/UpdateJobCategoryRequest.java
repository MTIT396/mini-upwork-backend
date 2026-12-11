package mtit.project.mini_upwork.controller.dto.job;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateJobCategoryRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    private String description;
}