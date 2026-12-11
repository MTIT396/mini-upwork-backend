package mtit.project.mini_upwork.service.dto.job;

import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.BudgetType;
import mtit.project.mini_upwork.repository.model.enumeration.JobStatus;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSearchCriteria {
    private String keyword;
    private Long categoryId;
    private List<Long> skillIds;
    private BudgetType budgetType;
    private BigDecimal minBudget;
    private BigDecimal maxBudget;
    private String currencyCode;
    private JobStatus status;
    private Long clientUserId;
}