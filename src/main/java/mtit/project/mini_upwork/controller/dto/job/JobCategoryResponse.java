package mtit.project.mini_upwork.controller.dto.job;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobCategoryResponse {
    private Long id;
    private String name;
    private String description;
    private Boolean isActive;
}