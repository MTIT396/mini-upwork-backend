package mtit.project.mini_upwork.service.provider;

import mtit.project.mini_upwork.repository.model.JpaJobCategory;

import java.util.List;
import java.util.Optional;

public interface IJobCategoryProvider {
    Optional<JpaJobCategory> findById(Long id);

    JpaJobCategory getByIdOrThrow(Long id);

    Optional<JpaJobCategory> findByName(String name);

    boolean existsByName(String name);

    List<JpaJobCategory> findAllActive();

    List<JpaJobCategory> findAll();

    JpaJobCategory save(JpaJobCategory entity);
}