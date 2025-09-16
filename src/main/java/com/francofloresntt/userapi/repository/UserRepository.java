package com.francofloresntt.userapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.francofloresntt.userapi.entity.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByEmail(String email);
    Optional<User> findByIdAndIsActiveTrue(UUID id);
    Optional<User> findByEmail(String email);


}