package mtit.project.mini_upwork.repository.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FreelancerSkillId implements Serializable {

    @Column(name = "freelancer_user_id")
    private Long freelancerUserId;

    @Column(name = "skill_id")
    private Long skillId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FreelancerSkillId that)) return false;
        return Objects.equals(freelancerUserId, that.freelancerUserId)
                && Objects.equals(skillId, that.skillId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(freelancerUserId, skillId);
    }
}