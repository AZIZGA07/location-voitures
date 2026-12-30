package com.poly.reservation_service.exception;

// Lancee quand on a besoin de vehicule-service et qu'il est en panne -> 503
public class ServiceIndisponibleException extends RuntimeException {
    public ServiceIndisponibleException(String message) {
        super(message);
    }
}
