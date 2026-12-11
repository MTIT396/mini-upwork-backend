package mtit.project.mini_upwork.service.dto.skill;

import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.ProficiencyLevel;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FreelancerSkillDto {
    private Long freelancerUserId;
    private Long skillId;
    private ProficiencyLevel proficiencyLevel;
    private BigDecimal yearsExperience;
}