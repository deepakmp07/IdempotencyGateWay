package org.example.idempotencyproject1.exception;

import org.springframework.http.HttpStatus;

public class MissingIdempotencyKeyException extends ApiException {
    public MissingIdempotencyKeyException() {
        super(HttpStatus.BAD_REQUEST, "Missing Idempotency-Key");
    }
}