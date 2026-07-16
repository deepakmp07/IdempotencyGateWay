package org.example.idempotencyproject1.enums;

public enum FailureType {
    TRANSIENT,
    LOGIC_BUG,
    BUSINESS_FAILURE;

    private FailureType() {
    }
}
