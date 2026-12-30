package com.poly.reservation_service.exception;

// Lancee quand le vehicule ne peut pas etre reserve -> 409
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
