package com.poly.auth_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// Ce que le client envoie pour creer un compte
// Pas de champ "role" : sinon n'importe qui pourrait se declarer ADMIN
@Data
public class RegisterRequest {

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(max = 50, message = "Le nom d'utilisateur est trop long")
    private String username;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 4, max = 50, message = "Le mot de passe doit contenir entre 4 et 50 caracteres")
    private String password;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email n'est pas valide")
    private String email;
}
