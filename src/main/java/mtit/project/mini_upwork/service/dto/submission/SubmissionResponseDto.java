package mtit.project.mini_upwork.service.dto.submission;

import lombok.*;

import java.time.LocalDateTime;

import mtit.project.mini_upwork.repository.model.enumeration.SubmissionStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionResponseDto {
    private Long id;
    private Long milestoneId;
    private Long contractId;
    private Integer version;
    private Long submittedByUserId;
    private String note;
    private SubmissionStatus status;
    private Long reviewerUserId;
    private String reviewFeedback;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
