package org.example.orderservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GlobalRuntimeException.class)
    public ResponseEntity<?> exception(GlobalRuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "error", "GlobalRuntimeException",
                        "message", ex.getMessage()
                ));
    }

    @ExceptionHandler(DuplicateActiveOrderException.class)
    public ResponseEntity<?> handleDuplicate(DuplicateActiveOrderException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                        "error", "DUPLICATE_ACTIVE_ORDER",
                        "message", ex.getMessage()
                ));
    }
}
