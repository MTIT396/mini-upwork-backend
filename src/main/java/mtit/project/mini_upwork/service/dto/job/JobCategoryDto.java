package mtit.project.mini_upwork.service.dto.job;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobCategoryDto {
    private Long id;
    private String name;
    private String description;
    private Boolean isActive;
}