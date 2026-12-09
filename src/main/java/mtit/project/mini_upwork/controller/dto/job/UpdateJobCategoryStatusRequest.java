package mtit.project.mini_upwork.controller.dto.job;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UpdateJobCategoryStatusRequest {

    @NotNull
    private Boolean isActive;
}