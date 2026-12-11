package mtit.project.mini_upwork.repository;

import mtit.project.mini_upwork.repository.model.JpaSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaSkillRepository extends JpaRepository<JpaSkill, Long> {
    Optional<JpaSkill> findByName(String name);

    boolean existsByName(String name);

    List<JpaSkill> findAllByIsActiveTrueOrderByNameAsc();
}