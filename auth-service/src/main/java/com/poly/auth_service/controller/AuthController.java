package com.poly.auth_service.controller;

import com.poly.auth_service.dto.LoginRequest;
import com.poly.auth_service.dto.LoginResponse;
import com.poly.auth_service.dto.RegisterRequest;
import com.poly.auth_service.dto.UserDTO;
import com.poly.auth_service.service.IAuthService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {

    private final IAuthService authService;

    // Creer un compte : 201 Created
    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    // Se connecter : 200 OK + jeton JWT, ou 401 si les identifiants sont faux
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
