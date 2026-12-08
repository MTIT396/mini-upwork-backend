package mtit.project.mini_upwork.service.dto.skill;

import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.ProficiencyLevel;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FreelancerSkillResponseDto {
    private Long skillId;
    private String skillName;
    private Boolean skillActive;
    private ProficiencyLevel proficiencyLevel;
    private BigDecimal yearsExperience;
}