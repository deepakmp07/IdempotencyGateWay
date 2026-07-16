package org.example.idempotencyproject1.service;

import lombok.AllArgsConstructor;
import lombok.Generated;
import org.example.idempotencyproject1.dto.PaymentRequest;
import org.example.idempotencyproject1.dto.PaymentResponse;
import org.example.idempotencyproject1.exception.ApiException;
import org.example.idempotencyproject1.exception.UnHandledException;
import org.example.idempotencyproject1.interfaces.PaymentGateWay;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class PaymentService {
    private final PaymentGateWay paymentGateway;

    public PaymentResponse createPayment(String IdempotencyKey, PaymentRequest paymentRequest, String failureType) throws ApiException, UnHandledException, InterruptedException {
        return this.paymentGateway.pay(IdempotencyKey, paymentRequest, failureType);
    }
}
