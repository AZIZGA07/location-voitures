package com.poly.reservation_service.exception;

// Lancee quand les dates sont incoherentes -> 400
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
