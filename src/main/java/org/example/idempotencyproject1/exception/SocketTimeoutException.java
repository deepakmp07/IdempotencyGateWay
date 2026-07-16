package org.example.idempotencyproject1.exception;


import org.springframework.http.HttpStatus;

public class SocketTimeoutException extends UnHandledException {
  public SocketTimeoutException() {
    super(HttpStatus.GATEWAY_TIMEOUT, "Failed Due to Network Issue");
  }
}