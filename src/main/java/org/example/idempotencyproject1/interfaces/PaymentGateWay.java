package org.example.idempotencyproject1.interfaces;

import org.example.idempotencyproject1.dto.PaymentRequest;
import org.example.idempotencyproject1.dto.PaymentResponse;
import org.example.idempotencyproject1.exception.ApiException;
import org.example.idempotencyproject1.exception.UnHandledException;

public interface PaymentGateWay {
    PaymentResponse pay(String IdempotencyKey, PaymentRequest paymentRequest);

    PaymentResponse pay(String IdempotencyKey, PaymentRequest paymentRequest, String failureType) throws ApiException, UnHandledException, InterruptedException;
}

