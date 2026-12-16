package mtit.project.mini_upwork.repository.model;

import jakarta.persistence.*;
import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.MilestoneStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "milestones", uniqueConstraints = @UniqueConstraint(name = "uq_milestones_contract_sequence", columnNames = {"contract_id", "sequence_no"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JpaMilestone extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long contractId;
    @Column(nullable = false)
    private Integer sequenceNo;
    @Column(nullable = false, length = 200)
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;
    private LocalDateTime dueAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private MilestoneStatus status = MilestoneStatus.PENDING;
    private LocalDateTime submittedAt;
    private LocalDateTime completedAt;
}
