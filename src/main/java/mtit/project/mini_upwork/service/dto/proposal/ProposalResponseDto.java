package mtit.project.mini_upwork.service.dto.proposal;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProposalResponseDto {
    private Long id;
    private Long jobId;
    private Long freelancerUserId;
    private String coverLetter;
    private BigDecimal proposedAmount;
    private String currencyCode;
    private Integer proposedDurationDays;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
