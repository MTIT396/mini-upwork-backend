package mtit.project.mini_upwork.controller.dto.user.freelancer;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateFreelancerProfileRequest {

    @Size(max = 200)
    private String title;

    private String bio;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal hourlyRate;

    @Size(max = 10)
    private String currency;

    @Size(max = 100)
    private String country;

    @Size(max = 500)
    private String avatarUrl;

    @Size(max = 30)
    private String availability;

    private Integer yearsOfExperience;
}