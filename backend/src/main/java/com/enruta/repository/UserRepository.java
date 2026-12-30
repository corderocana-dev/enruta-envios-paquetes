package com.enruta.repository;

import com.enruta.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    /** El email debe llegar en minúsculas, como lo guarda {@link User}. */
    Optional<User> findByEmail(String email);
}
