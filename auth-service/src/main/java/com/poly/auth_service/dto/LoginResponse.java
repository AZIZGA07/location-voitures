package com.poly.auth_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// Ce que le serveur renvoie apres un login reussi
@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
}
