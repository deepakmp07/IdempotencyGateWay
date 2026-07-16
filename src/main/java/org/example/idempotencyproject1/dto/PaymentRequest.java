package org.example.idempotencyproject1.dto;

public record PaymentRequest(Long userId, double amount) {
}
