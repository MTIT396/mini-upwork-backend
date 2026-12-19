package mtit.project.mini_upwork.repository.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "submission_files")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JpaSubmissionFile extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, updatable = false)
    private Long submissionId;
    @Column(nullable = false, length = 255, updatable = false)
    private String fileName;
    @Column(nullable = false, length = 1000)
    private String fileUrl;
    @Column(length = 100, updatable = false)
    private String fileType;
    private Long fileSize;
}
