package org.example.idempotencyproject1.exception;

import org.springframework.http.HttpStatus;

public class DuplicateKeyException extends ApiException {
    public DuplicateKeyException() {
        super(HttpStatus.BAD_REQUEST, "DuplicateKey with different Body");
    }
}
