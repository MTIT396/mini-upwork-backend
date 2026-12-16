package mtit.project.mini_upwork.controller.dto.milestone;

import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.MilestoneStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class MilestoneResponse {
    private Long id, contractId;
    private Integer sequenceNo;
    private String title, description;
    private BigDecimal amount;
    private LocalDateTime dueAt, submittedAt, completedAt, createdAt, updatedAt;
    private MilestoneStatus status;
}
