package org.example.orderservice.exception;

public class DuplicateActiveOrderException extends RuntimeException {
    public DuplicateActiveOrderException(String message) {
        super(message);
    }
}
