package mtit.project.mini_upwork.controller.dto.submission;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestRevisionRequest {
    @NotBlank
    @Size(max = 20000)
    private String reviewFeedback;
}
