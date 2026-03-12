package com.reto.reactivo.domain.exception;

public class BootcampException extends RuntimeException {
    public BootcampException(String message) {
        super(message);
    }
    public BootcampException(String message, Throwable cause) {
        super(message, cause);
    }
}
