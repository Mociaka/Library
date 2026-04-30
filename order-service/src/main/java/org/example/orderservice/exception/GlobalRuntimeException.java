package org.example.orderservice.exception;

public class GlobalRuntimeException extends RuntimeException {
    public GlobalRuntimeException(String message) {
        super(message);
    }
}
