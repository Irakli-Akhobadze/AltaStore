package com.example.altastore.repository;

import com.example.altastore.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<User> findLockedByUserId(Long id);


    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
