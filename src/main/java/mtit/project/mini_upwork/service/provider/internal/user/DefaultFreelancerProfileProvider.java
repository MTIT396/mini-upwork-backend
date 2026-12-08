package mtit.project.mini_upwork.service.provider.internal.user;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.repository.JpaFreelancerProfileRepository;
import mtit.project.mini_upwork.repository.model.JpaFreelancerProfile;
import mtit.project.mini_upwork.service.provider.IFreelancerProfileProvider;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DefaultFreelancerProfileProvider implements IFreelancerProfileProvider {

    private final JpaFreelancerProfileRepository jpaFreelancerProfileRepository;

    @Override
    public Optional<JpaFreelancerProfile> findByUserId(Long userId) {
        return jpaFreelancerProfileRepository.findByUserId(userId);
    }

    @Override
    public JpaFreelancerProfile getByUserIdOrThrow(Long userId) {
        return jpaFreelancerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFound(
                        "Freelancer profile not found for user: " + userId));
    }

    @Override
    public boolean existsByUserId(Long userId) {
        return jpaFreelancerProfileRepository.existsByUserId(userId);
    }

    @Override
    public JpaFreelancerProfile save(JpaFreelancerProfile entity) {
        return jpaFreelancerProfileRepository.save(entity);
    }

    @Override
    public void deleteByUserId(Long userId) {
        jpaFreelancerProfileRepository.deleteByUserId(userId);
    }
}