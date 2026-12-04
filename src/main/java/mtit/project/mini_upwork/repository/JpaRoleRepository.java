package mtit.project.mini_upwork.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import mtit.project.mini_upwork.repository.model.JpaRole;
import mtit.project.mini_upwork.repository.model.enumeration.Role;

public interface JpaRoleRepository extends JpaRepository<JpaRole, Integer> {
    JpaRole findByName(Role name);
}
