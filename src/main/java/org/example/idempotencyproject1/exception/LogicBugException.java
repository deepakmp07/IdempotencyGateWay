package org.example.idempotencyproject1.exception;

import org.springframework.http.HttpStatus;

public class LogicBugException extends UnHandledException {
    public LogicBugException() {
        super(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error");
    }
}