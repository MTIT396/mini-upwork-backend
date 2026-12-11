package mtit.project.mini_upwork.controller.dto.job;

import jakarta.validation.constraints.*;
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
public class UpdateJobRequest {

    @NotNull
    private Long categoryId;

    @NotBlank
    @Size(max = 200)
    private String title;

    @NotBlank
    private String description;

    @NotNull
    private BudgetType budgetType;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal budgetMin;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal budgetMax;

    @NotBlank
    @Size(min = 3, max = 3)
    private String currencyCode;

    private LocalDate deadline;

    private List<Long> skillIds;
}