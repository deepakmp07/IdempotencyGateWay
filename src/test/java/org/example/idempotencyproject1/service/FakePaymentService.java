package org.example.idempotencyproject1.service;

import org.example.idempotencyproject1.dto.PaymentRequest;
import org.example.idempotencyproject1.dto.PaymentResponse;
import org.example.idempotencyproject1.enums.PaymentStatus;
import org.example.idempotencyproject1.exception.*;
import org.example.idempotencyproject1.exception.IllegalArgumentException;
import org.example.idempotencyproject1.interfaces.PaymentGateWay;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.ConnectException;
import java.util.UUID;

@Profile("test")
@Component
public class FakePaymentService implements PaymentGateWay {
    @Override
    public PaymentResponse pay(String IdempotencyKey, PaymentRequest paymentRequest) {
        return null;
    }

    @Override
    public PaymentResponse pay(String IdempotencyKey, PaymentRequest paymentRequest, String failureType) throws ApiException, UnHandledException, InterruptedException {
        switch (failureType) {
            case "SocketTimeoutException":
                throw new SocketTimeoutException();
            case "IllegalArgumentException":
                throw new IllegalArgumentException();
            case "LogicBug":
                throw new LogicBugException();
            case "ConnectionException":
                throw new ConnectionException();
        }
        return new PaymentResponse(UUID.randomUUID().getLeastSignificantBits(), PaymentStatus.Success);
    }
}
