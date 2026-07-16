package org.example.idempotencyproject1.exception;

import org.springframework.http.HttpStatus;

public class RequestFailedException extends ApiException {
    public RequestFailedException() {
        super(HttpStatus.BAD_REQUEST, "Request Failed");
    }
}
