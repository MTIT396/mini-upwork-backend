package mtit.project.mini_upwork.service.provider;

import mtit.project.mini_upwork.repository.model.JpaFreelancerProfile;

import java.util.Optional;

public interface IFreelancerProfileProvider {
    Optional<JpaFreelancerProfile> findByUserId(Long userId);

    JpaFreelancerProfile getByUserIdOrThrow(Long userId);

    boolean existsByUserId(Long userId);

    JpaFreelancerProfile save(JpaFreelancerProfile entity);

    void deleteByUserId(Long userId);
}