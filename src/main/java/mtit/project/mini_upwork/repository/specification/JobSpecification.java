package mtit.project.mini_upwork.repository.specification;

import jakarta.persistence.criteria.Join;
import mtit.project.mini_upwork.repository.model.JpaJob;
import mtit.project.mini_upwork.repository.model.JpaJobSkill;
import mtit.project.mini_upwork.repository.model.enumeration.BudgetType;
import mtit.project.mini_upwork.repository.model.enumeration.JobStatus;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

public class JobSpecification {

    public static Specification<JpaJob> hasStatus(JobStatus status) {
        return (root, query, cb) -> status == null
                ? cb.conjunction()
                : cb.equal(root.get("status"), status);
    }

    public static Specification<JpaJob> hasStatusIn(Collection<JobStatus> statuses) {
        return (root, query, cb) -> statuses == null || statuses.isEmpty()
                ? cb.conjunction()
                : root.get("status").in(statuses);
    }

    public static Specification<JpaJob> hasCategory(Long categoryId) {
        return (root, query, cb) -> categoryId == null
                ? cb.conjunction()
                : cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<JpaJob> hasKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return cb.conjunction();
            var like = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), like),
                    cb.like(cb.lower(root.get("description")), like)
            );
        };
    }

    public static Specification<JpaJob> hasSkillIds(List<Long> skillIds) {
        return (root, query, cb) -> {
            if (skillIds == null || skillIds.isEmpty()) return cb.conjunction();
            query.distinct(true);
            Join<JpaJob, JpaJobSkill> join = root.join("jobSkills");
            return join.get("skill").get("id").in(skillIds);
        };
    }

    public static Specification<JpaJob> hasBudgetType(BudgetType budgetType) {
        return (root, query, cb) -> budgetType == null
                ? cb.conjunction()
                : cb.equal(root.get("budgetType"), budgetType);
    }

    public static Specification<JpaJob> hasMinBudget(BigDecimal minBudget) {
        return (root, query, cb) -> minBudget == null
                ? cb.conjunction()
                : cb.greaterThanOrEqualTo(root.get("budgetMax"), minBudget);
    }

    public static Specification<JpaJob> hasMaxBudget(BigDecimal maxBudget) {
        return (root, query, cb) -> maxBudget == null
                ? cb.conjunction()
                : cb.lessThanOrEqualTo(root.get("budgetMin"), maxBudget);
    }

    public static Specification<JpaJob> hasCurrency(String currencyCode) {
        return (root, query, cb) -> currencyCode == null || currencyCode.isBlank()
                ? cb.conjunction()
                : cb.equal(cb.upper(root.get("currencyCode")), currencyCode.toUpperCase());
    }

    public static Specification<JpaJob> hasClientUserId(Long clientUserId) {
        return (root, query, cb) -> clientUserId == null
                ? cb.conjunction()
                : cb.equal(root.get("clientUserId"), clientUserId);
    }
}