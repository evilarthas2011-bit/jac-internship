package com.kuleshov.userservice.exception;

public class PaymentCardNotFoundException extends  RuntimeException {
    public PaymentCardNotFoundException (String messege) {super(messege);}
}
