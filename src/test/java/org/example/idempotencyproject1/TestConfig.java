package org.example.idempotencyproject1;

import org.example.idempotencyproject1.interfaces.PaymentGateWay;
import org.example.idempotencyproject1.service.FakePaymentService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestConfig {

    @Bean
    @Primary
    public PaymentGateWay paymentExceptionIntegrationTest() {
        return new FakePaymentService();
    }
}