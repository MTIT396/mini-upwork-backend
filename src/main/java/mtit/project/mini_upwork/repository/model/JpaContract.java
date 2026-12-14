package mtit.project.mini_upwork.repository.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "contracts", uniqueConstraints = {
    @UniqueConstraint(name = "uq_contracts_id_parties", columnNames = {"id", "client_user_id", "freelancer_user_id"}),
    @UniqueConstraint(name = "uq_contracts_id_client", columnNames = {"id", "client_user_id"}),
    @UniqueConstraint(name = "uq_contracts_id_freelancer", columnNames = {"id", "freelancer_user_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JpaContract {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private Long proposalId;
    @Column(nullable = false)
    private Long jobId;
    @Column(nullable = false)
    private Long clientUserId;
    @Column(nullable = false)
    private Long freelancerUserId;
    @Column(nullable = false, length = 200)
    private String title;
    @Column(columnDefinition = "TEXT")
    private String terms;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmount;
    @Column(nullable = false, length = 3, columnDefinition = "CHAR(3)")
    private String currencyCode;
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING";
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void create() { createdAt = updatedAt = LocalDateTime.now(); }
    @PreUpdate
    void update() { updatedAt = LocalDateTime.now(); }
}
