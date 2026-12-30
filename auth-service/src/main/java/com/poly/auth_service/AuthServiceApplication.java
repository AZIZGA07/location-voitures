package com.poly.auth_service;

import com.poly.auth_service.entities.AppRole;
import com.poly.auth_service.entities.AppUser;
import com.poly.auth_service.repository.RoleRepository;
import com.poly.auth_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.UUID;

@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }

    // Jeu d'essai, insere au demarrage seulement si la base est vide
    @Bean
    CommandLineRunner initDonnees(UserRepository users, RoleRepository roles, PasswordEncoder passwordEncoder,
                                  @Value("${app.seed.user-password}") String motDePasseUser,
                                  @Value("${app.seed.admin-password}") String motDePasseAdmin) {
        return args -> {
            // save() sur un role deja present ne cree pas de doublon : le nom est l'identifiant
            AppRole roleUser = roles.save(new AppRole("USER"));
            AppRole roleAdmin = roles.save(new AppRole("ADMIN"));

            if (users.count() > 0) {
                return;
            }
            users.save(AppUser.builder().id(UUID.randomUUID().toString())
                    .username("user").password(passwordEncoder.encode(motDePasseUser)) // hachage BCrypt
                    .email("user@example.com").roles(List.of(roleUser)).build());
            users.save(AppUser.builder().id(UUID.randomUUID().toString())
                    .username("admin").password(passwordEncoder.encode(motDePasseAdmin))
                    .email("admin@example.com").roles(List.of(roleUser, roleAdmin)).build());
            System.out.println(">>> [auth-service] Jeu d'essai insere");
        };
    }
}
