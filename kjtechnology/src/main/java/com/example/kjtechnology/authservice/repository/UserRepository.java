package com.example.kjtechnology.authservice.repository;

import com.example.kjtechnology.authservice.entity.User;
import com.example.kjtechnology.authservice.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);


    List<User> findByCreatedBy(UUID createdBy);


    List<User> findByCreatedByAndActive(UUID createdBy, boolean active);
}