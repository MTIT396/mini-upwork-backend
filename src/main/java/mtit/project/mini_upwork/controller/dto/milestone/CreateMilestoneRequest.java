package mtit.project.mini_upwork.controller.dto.milestone;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class CreateMilestoneRequest {
    @NotNull
    @Positive
    private Integer sequenceNo;
    @NotBlank
    @Size(max = 200)
    private String title;
    private String description;
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;
    private LocalDateTime dueAt;
}
