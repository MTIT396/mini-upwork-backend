package mtit.project.mini_upwork.controller.dto.proposal;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateProposalRequest {
    @NotBlank
    private String coverLetter;
    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 12, fraction = 2)
    private BigDecimal proposedAmount;
    @NotBlank
    @Pattern(regexp = "[A-Z]{3}")
    private String currencyCode;
    @NotNull
    @Positive
    private Integer proposedDurationDays;
}
