package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.JpaJobCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaJobCategoryRepository extends JpaRepository<JpaJobCategory, Long> {
    Optional<JpaJobCategory> findByName(String name);

    boolean existsByName(String name);

    List<JpaJobCategory> findAllByIsActiveTrueOrderByNameAsc();
}