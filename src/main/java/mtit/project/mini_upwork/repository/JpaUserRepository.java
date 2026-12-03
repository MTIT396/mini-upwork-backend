package mtit.project.mini_upwork.repository;

import lombok.NonNull;
import mtit.project.mini_upwork.repository.model.JpaUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.Optional;


@Repository
public interface JpaUserRepository extends JpaRepository<JpaUser, Long> {
    Optional<JpaUser> findByUsername(String username);

    Optional<JpaUser> findByEmail(String email);

    Page<JpaUser> findAll(@NonNull Pageable pageable);

}
