package org.example.idempotencyproject1.service;

import lombok.AllArgsConstructor;
import org.example.idempotencyproject1.dto.PaymentRequest;
import org.example.idempotencyproject1.dto.PaymentResponse;
import org.example.idempotencyproject1.enums.PaymentStatus;
import org.example.idempotencyproject1.exception.ApiException;
import org.example.idempotencyproject1.exception.UnHandledException;
import org.example.idempotencyproject1.interfaces.PaymentGateWay;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
@Profile("prod")
public class StripePaymentService implements PaymentGateWay {
    public PaymentResponse pay(String IdempotencyKey, PaymentRequest paymentRequest) {
        return new PaymentResponse(UUID.randomUUID().getLeastSignificantBits(), PaymentStatus.Success);
    }

    public PaymentResponse pay(String IdempotencyKey, PaymentRequest paymentRequest, String failureType) throws ApiException, UnHandledException {
        return this.pay(IdempotencyKey, paymentRequest);
    }
}

