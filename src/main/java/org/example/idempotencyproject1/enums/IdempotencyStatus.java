package org.example.idempotencyproject1.enums;

public enum IdempotencyStatus {
    IN_PROGRESS,
    COMPLETED,
    FAILED;

    private IdempotencyStatus() {
    }
}
