package org.example.idempotencyproject1.exception;

import lombok.Generated;
import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    @Generated
    public HttpStatus getStatus() {
        return this.status;
    }
}