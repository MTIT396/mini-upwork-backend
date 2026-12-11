package mtit.project.mini_upwork.service.dto.user;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientProfileDto {
    private Long id;
    private Long userId;
    private String companyName;
    private String website;
    private String description;
    private String industry;
    private String country;
    private String avatarUrl;
}