package mtit.project.mini_upwork.service.dto.user;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FreelancerProfileDto {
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