package mtit.project.mini_upwork.controller.dto.skill;

import jakarta.validation.constraints.DecimalMin;
import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.ProficiencyLevel;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateFreelancerSkillRequest {

    private ProficiencyLevel proficiencyLevel;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal yearsExperience;
}