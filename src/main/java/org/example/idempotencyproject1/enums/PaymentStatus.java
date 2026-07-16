package org.example.idempotencyproject1.enums;

public enum PaymentStatus {
    Pending,
    Success,
    Failed;

    private PaymentStatus() {
    }
}
