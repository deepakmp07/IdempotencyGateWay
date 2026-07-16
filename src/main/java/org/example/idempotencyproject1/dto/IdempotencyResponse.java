package org.example.idempotencyproject1.dto;

import org.springframework.http.HttpStatus;

public record IdempotencyResponse(HttpStatus httpStatus, String responseBody) {
}
