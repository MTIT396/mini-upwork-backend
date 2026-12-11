package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.JpaFreelancerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaFreelancerProfileRepository extends JpaRepository<JpaFreelancerProfile, Long> {
    Optional<JpaFreelancerProfile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    void deleteByUserId(Long userId);
}