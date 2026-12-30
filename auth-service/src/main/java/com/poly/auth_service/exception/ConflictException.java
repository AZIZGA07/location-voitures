package com.poly.auth_service.exception;

// Nom d'utilisateur deja utilise -> 409
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
