package mtit.project.mini_upwork.repository.model;

import jakarta.persistence.*;
import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.ProficiencyLevel;

import java.math.BigDecimal;

@Entity
@Table(name = "freelancer_skills")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JpaFreelancerSkill {

    @EmbeddedId
    private FreelancerSkillId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("skillId")                                  // map với id.skillId
    @JoinColumn(name = "skill_id", nullable = false)
    private JpaSkill skill;

    @Enumerated(EnumType.STRING)
    @Column(name = "proficiency_level", length = 30)
    private ProficiencyLevel proficiencyLevel;

    @Column(name = "years_experience", precision = 4, scale = 1)
    private BigDecimal yearsExperience;
}