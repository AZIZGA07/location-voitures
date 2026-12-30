package com.poly.auth_service.repository;

import com.poly.auth_service.entities.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<AppUser, String> {

    AppUser findByUsername(String username);

    boolean existsByUsername(String username);
}
