package mtit.project.mini_upwork.controller.dto.job;

import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.BudgetType;
import mtit.project.mini_upwork.repository.model.enumeration.JobStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponse {
    private Long id;
    private Long clientUserId;
    private Long categoryId;
    private String categoryName;
    private String title;
    private String description;
    private BudgetType budgetType;
    private BigDecimal budgetMin;
    private BigDecimal budgetMax;
    private String currencyCode;
    private JobStatus status;
    private LocalDate deadline;
    private List<JobSkillItem> skills;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class JobSkillItem {
        private Long skillId;
        private String skillName;
    }
}