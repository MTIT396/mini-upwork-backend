package mtit.project.mini_upwork.repository.model;

import jakarta.persistence.*;
import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.SubmissionStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "submissions",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_submissions_milestone_version",
                columnNames = {"milestone_id", "version"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JpaSubmission extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, updatable = false)
    private Long milestoneId;
    @Column(nullable = false, updatable = false)
    private Long contractId;
    @Column(nullable = false, updatable = false)
    private Integer version;
    @Column(nullable = false, updatable = false)
    private Long submittedByUserId;
    @Column(columnDefinition = "TEXT", updatable = false)
    private String note;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private SubmissionStatus status = SubmissionStatus.PENDING;
    private Long reviewerUserId;
    @Column(columnDefinition = "TEXT")
    private String reviewFeedback;
    private LocalDateTime reviewedAt;
}
