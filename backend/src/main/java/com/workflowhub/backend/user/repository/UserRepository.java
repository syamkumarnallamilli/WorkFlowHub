package com.workflowhub.backend.user.repository;

import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.entity.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    Optional<User> findByIdAndStatus(
            Long id,
            UserStatus status
    );
}