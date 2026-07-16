package org.example.idempotencyproject1.service;

import jakarta.servlet.ServletException;
import org.example.idempotencyproject1.enums.FailureType;
import org.springframework.stereotype.Service;

import java.net.ConnectException;
import java.net.SocketTimeoutException;

@Service
public class FailureClassifierService {
    public FailureClassifierService() {
    }

    public FailureType classify(Exception exception) {
        Throwable actual = exception;
        if (exception instanceof ServletException servletException) {
            if (servletException.getCause() != null) {
                actual = servletException.getCause();
            }
        }

        if (actual instanceof SocketTimeoutException) {
            return FailureType.TRANSIENT;
        } else if (actual instanceof ConnectException) {
            return FailureType.TRANSIENT;
        } else {
            return actual instanceof IllegalArgumentException ? FailureType.BUSINESS_FAILURE : FailureType.LOGIC_BUG;
        }
    }
}
