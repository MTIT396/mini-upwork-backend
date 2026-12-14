package mtit.project.mini_upwork.controller.dto.proposal;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class ProposalResponse {
    private Long id;
    private Long jobId;
    private Long freelancerUserId;
    private String coverLetter;
    private String currencyCode;
    private String status;
    private BigDecimal proposedAmount;
    private Integer proposedDurationDays;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
