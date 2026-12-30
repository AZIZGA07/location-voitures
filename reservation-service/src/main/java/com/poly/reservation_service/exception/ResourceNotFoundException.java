package com.poly.reservation_service.exception;

// Lancee quand un id n'existe pas en base -> 404
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
