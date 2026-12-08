package mtit.project.mini_upwork.controller.dto.skill;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UpdateSkillStatusRequest {
    @NotNull
    private Boolean isActive;
}