package org.example.authservice.repository;

import org.example.authservice.entities.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<AppUser, String> {
    AppUser findByUsername(String username);
    boolean existsByUsername(String username);
}