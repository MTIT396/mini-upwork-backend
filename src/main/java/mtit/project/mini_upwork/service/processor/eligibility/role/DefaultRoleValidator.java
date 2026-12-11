package mtit.project.mini_upwork.service.processor.eligibility.role;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.repository.JpaUserRepository;
import mtit.project.mini_upwork.repository.model.JpaPermission;
import org.springframework.stereotype.Component;
import mtit.project.mini_upwork.exception.RoleInsufficientException;
import mtit.project.mini_upwork.repository.model.enumeration.Permission;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;

@Component
@Slf4j(topic = "ROLE-VALIDATOR")
@RequiredArgsConstructor
public class DefaultRoleValidator implements IEligibilityRoleValidator {
    private final JpaUserRepository jpaUserRepository;

    @Override
    public void validate(Long userId, Permission permission) {
        var user = jpaUserRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFound("User not found: " + userId)
                );

        var userPermissions = user.getRoles()
                .stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(JpaPermission::getName)
                .distinct()
                .toList();

        log.info("Get permission user {}: {}", userId, userPermissions);

        boolean hasPermission = userPermissions.contains(permission);

        if (!hasPermission) {
            throw new RoleInsufficientException(
                    "User: " + userId + " does not have permission " + permission
            );
        }
    }
}