package com.poly.vehicule_service.exception;

// Lancee quand une valeur unique existe deja -> 409
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
