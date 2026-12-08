package mtit.project.mini_upwork.service.dto.skill;

import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.ProficiencyLevel;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SkillDto {
    private Long id;
    private String name;
    private Boolean isActive;
}