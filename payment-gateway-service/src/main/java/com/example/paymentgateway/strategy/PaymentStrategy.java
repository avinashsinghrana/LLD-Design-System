package com.example.paymentgateway.strategy;

import com.example.paymentgateway.model.PaymentMethod;
import com.example.paymentgateway.model.PaymentRequest;
import com.example.paymentgateway.model.Transaction;

public interface PaymentStrategy {
    PaymentMethod getSupportedMethod();
    boolean processPayment(PaymentRequest request, Transaction transaction);
}
