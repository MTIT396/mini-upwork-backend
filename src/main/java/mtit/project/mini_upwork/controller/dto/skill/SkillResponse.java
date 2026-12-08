package mtit.project.mini_upwork.controller.dto.skill;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SkillResponse {
    private Long id;
    private String name;
    private Boolean isActive;
}