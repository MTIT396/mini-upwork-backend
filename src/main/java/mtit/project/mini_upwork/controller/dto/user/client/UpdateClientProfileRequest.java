package mtit.project.mini_upwork.controller.dto.user.client;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateClientProfileRequest {
    @Size(max = 150)
    private String companyName;

    @Size(max = 255)
    private String website;

    private String description;

    @Size(max = 100)
    private String industry;

    @Size(max = 100)
    private String country;

    @Size(max = 500)
    private String avatarUrl;
}