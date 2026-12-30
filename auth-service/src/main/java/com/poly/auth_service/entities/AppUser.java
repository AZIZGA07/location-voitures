package com.poly.auth_service.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUser {

    @Id
    private String id;

    @Column(unique = true, nullable = false)
    private String username;

    // Contient l'empreinte BCrypt, jamais le mot de passe en clair
    @Column(nullable = false)
    private String password;

    private String email;

    // EAGER : les roles sont charges en meme temps que l'utilisateur
    @ManyToMany(fetch = FetchType.EAGER)
    private List<AppRole> roles;
}
