package mtit.project.mini_upwork.controller.dto.contract;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class ContractResponse {
    private Long id, proposalId, jobId, clientUserId, freelancerUserId;
    private String title, terms, currencyCode, status;
    private BigDecimal totalAmount;
    private LocalDateTime startAt, endAt, createdAt, updatedAt;
}
