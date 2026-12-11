package mtit.project.mini_upwork.service.dto.job;

import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.BudgetType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobDto {
    private Long clientUserId;
    private Long categoryId;
    private String title;
    private String description;
    private BudgetType budgetType;
    private BigDecimal budgetMin;
    private BigDecimal budgetMax;
    private String currencyCode;
    private LocalDate deadline;
    private List<Long> skillIds;
}