package com.poly.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// Ce que le client envoie pour se connecter
@Data
public class LoginRequest {

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    private String username;

    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;
}
