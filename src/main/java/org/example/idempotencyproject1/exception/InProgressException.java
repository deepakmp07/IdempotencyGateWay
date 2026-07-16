package org.example.idempotencyproject1.exception;

import org.springframework.http.HttpStatus;

public class InProgressException extends ApiException {
    public InProgressException() {
        super(HttpStatus.BAD_REQUEST, "Request is in Progress");
    }
}
