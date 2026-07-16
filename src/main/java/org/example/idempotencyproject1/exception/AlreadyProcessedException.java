package org.example.idempotencyproject1.exception;

import org.springframework.http.HttpStatus;

public class AlreadyProcessedException extends ApiException {
    public AlreadyProcessedException() {
        super(HttpStatus.ALREADY_REPORTED, "Already Reported");
    }
}
