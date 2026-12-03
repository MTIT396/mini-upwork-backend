package mtit.project.mini_upwork.common.web.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;


@Data
@AllArgsConstructor
@Builder
public class ErrorObject {
    @JsonProperty("error_message")
    private String errorMessage;
}
