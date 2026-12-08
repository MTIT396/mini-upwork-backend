package mtit.project.mini_upwork.controller.dto.user;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FreelancerProfileResponse {
    private Long id;
    private Long userId;
    private String title;
    private String bio;
    private BigDecimal hourlyRate;
    private String currency;
    private String country;
    private String avatarUrl;
    private String availability;
    private Integer yearsOfExperience;
}