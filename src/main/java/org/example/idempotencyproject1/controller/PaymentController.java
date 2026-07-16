package org.example.idempotencyproject1.controller;//
import lombok.AllArgsConstructor;
import lombok.Generated;
import org.example.idempotencyproject1.dto.PaymentRequest;
import org.example.idempotencyproject1.dto.PaymentResponse;
import org.example.idempotencyproject1.exception.ApiException;
import org.example.idempotencyproject1.exception.UnHandledException;
import org.example.idempotencyproject1.service.PaymentService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/payments"})
@AllArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping({"/createpayment"})
    public PaymentResponse createPayment(@RequestHeader("Idempotency-Key") String idempotencyKey, @RequestBody PaymentRequest paymentRequest, @RequestParam(required = false) String failureType) throws ApiException, UnHandledException, InterruptedException {
        return this.paymentService.createPayment(idempotencyKey, paymentRequest, failureType);
    }
}
