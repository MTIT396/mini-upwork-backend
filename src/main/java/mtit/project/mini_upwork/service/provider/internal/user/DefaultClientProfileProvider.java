package mtit.project.mini_upwork.service.provider.internal.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.repository.JpaClientProfileRepository;
import mtit.project.mini_upwork.repository.model.JpaClientProfile;
import mtit.project.mini_upwork.controller.dto.user.client.ClientProfileRequest;
import mtit.project.mini_upwork.service.provider.IClientProfileProvider;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j(topic = "CLIENT-PROFILE-PROVIDER")
@Component
@RequiredArgsConstructor
public class DefaultClientProfileProvider implements IClientProfileProvider {

    private final JpaClientProfileRepository jpaClientProfileRepository;

    @Override
    public Optional<JpaClientProfile> findByUserId(Long userId) {
        return jpaClientProfileRepository.findByUserId(userId);
    }

    @Override
    public JpaClientProfile getByUserIdOrThrow(Long userId) {
        return jpaClientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFound("Client profile not found for user: " + userId));
    }

    @Override
    public boolean existsByUserId(Long userId) {
        return jpaClientProfileRepository.existsByUserId(userId);
    }

    @Override
    public JpaClientProfile save(JpaClientProfile profile) {
        return jpaClientProfileRepository.save(profile);
    }

    @Override
    public JpaClientProfile create(Long userId, ClientProfileRequest request) {
        var profile = JpaClientProfile.builder()
                .userId(userId)
                .companyName(request.getCompanyName())
                .website(request.getWebsite())
                .description(request.getDescription())
                .industry(request.getIndustry())
                .country(request.getCountry())
                .avatarUrl(request.getAvatarUrl())
                .build();
        return jpaClientProfileRepository.save(profile);
    }

    @Override
    public JpaClientProfile update(JpaClientProfile existing, ClientProfileRequest request) {
        existing.setCompanyName(request.getCompanyName());
        existing.setWebsite(request.getWebsite());
        existing.setDescription(request.getDescription());
        existing.setIndustry(request.getIndustry());
        existing.setCountry(request.getCountry());
        existing.setAvatarUrl(request.getAvatarUrl());
        return jpaClientProfileRepository.save(existing);
    }

    @Override
    public void deleteByUserId(Long userId) {
        jpaClientProfileRepository.deleteByUserId(userId);
    }
}