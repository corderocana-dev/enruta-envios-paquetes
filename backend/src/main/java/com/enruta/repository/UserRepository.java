package com.enruta.repository;

import com.enruta.entity.Role;
import com.enruta.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    /** El email debe llegar en minúsculas, como lo guarda {@link User}. */
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByIdAndRole(Long id, Role role);

    List<User> findByRoleOrderByFullNameAsc(Role role);
}
