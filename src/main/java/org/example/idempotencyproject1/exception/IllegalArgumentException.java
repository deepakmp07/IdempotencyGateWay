package org.example.idempotencyproject1.exception;

import org.springframework.http.HttpStatus;

public class IllegalArgumentException extends UnHandledException {
    public IllegalArgumentException() {
        super(HttpStatus.BAD_REQUEST, "IllegalArgumentException");
    }
}
