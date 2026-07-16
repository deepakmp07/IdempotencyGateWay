package org.example.idempotencyproject1.exception;

import org.springframework.http.HttpStatus;

public class ConnectionException extends UnHandledException {
    public ConnectionException() {
        super(HttpStatus.SERVICE_UNAVAILABLE, "ConnectionException");
    }
}
