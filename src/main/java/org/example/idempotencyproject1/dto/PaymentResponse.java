package org.example.idempotencyproject1.dto;

import org.example.idempotencyproject1.enums.PaymentStatus;

public record PaymentResponse(Long transactionId, PaymentStatus status) {
}
