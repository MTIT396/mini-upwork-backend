package mtit.project.mini_upwork.service.provider;

import mtit.project.mini_upwork.repository.model.JpaClientProfile;
import mtit.project.mini_upwork.controller.dto.user.client.ClientProfileRequest;

import java.util.Optional;

public interface IClientProfileProvider {
    Optional<JpaClientProfile> findByUserId(Long userId);

    JpaClientProfile getByUserIdOrThrow(Long userId);

    boolean existsByUserId(Long userId);

    JpaClientProfile save(JpaClientProfile profile);

    JpaClientProfile create(Long userId, ClientProfileRequest request);

    JpaClientProfile update(JpaClientProfile existing, ClientProfileRequest request);

    void deleteByUserId(Long userId);
}