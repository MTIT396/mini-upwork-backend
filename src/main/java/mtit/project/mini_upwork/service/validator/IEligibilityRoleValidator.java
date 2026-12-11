package mtit.project.mini_upwork.service.validator;

import mtit.project.mini_upwork.repository.model.enumeration.Permission;

public interface IEligibilityRoleValidator {
    void validate(Long userId, Permission permission);
}
