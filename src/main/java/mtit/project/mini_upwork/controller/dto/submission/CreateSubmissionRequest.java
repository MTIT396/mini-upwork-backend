package mtit.project.mini_upwork.controller.dto.submission;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateSubmissionRequest {
    @Size(max = 20000)
    private String note;
}
