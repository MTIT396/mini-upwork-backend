package mtit.project.mini_upwork.controller.dto.user.client;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientProfileResponse {
    private Long id;
    private Long userId;
    private String companyName;
    private String website;
    private String description;
    private String industry;
    private String country;
    private String avatarUrl;
}