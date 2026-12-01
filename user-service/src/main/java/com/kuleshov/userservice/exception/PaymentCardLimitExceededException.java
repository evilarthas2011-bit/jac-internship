package com.kuleshov.userservice.exception;

public class PaymentCardLimitExceededException extends RuntimeException {
    public PaymentCardLimitExceededException(String message) {
        super(message);
    }
}
