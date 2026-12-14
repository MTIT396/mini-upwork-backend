package mtit.project.mini_upwork.repository.model;
import jakarta.persistence.*;
import lombok.*;
import mtit.project.mini_upwork.repository.model.enumeration.ProposalStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="proposals", uniqueConstraints=@UniqueConstraint(name="uq_proposals_job_freelancer",columnNames={"job_id","freelancer_user_id"})) @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JpaProposal {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="job_id",nullable=false) private Long jobId;
    @Column(name="freelancer_user_id",nullable=false) private Long freelancerUserId;
    @Column(nullable=false,columnDefinition="TEXT") private String coverLetter;
    @Column(nullable=false,precision=14,scale=2) private BigDecimal proposedAmount;
    @Column(nullable=false,length=3) private String currencyCode;
    @Column(nullable=false) private Integer proposedDurationDays;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) @Builder.Default private ProposalStatus status=ProposalStatus.SUBMITTED;
    @Column(nullable=false,updatable=false) private LocalDateTime createdAt;
    @Column(nullable=false) private LocalDateTime updatedAt;
    @PrePersist void create(){createdAt=updatedAt=LocalDateTime.now();} @PreUpdate void update(){updatedAt=LocalDateTime.now();} }

