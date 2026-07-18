package com.example.paymentgateway.strategy;

import com.example.paymentgateway.model.PaymentMethod;
import com.example.paymentgateway.model.PaymentRequest;
import com.example.paymentgateway.model.Transaction;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class CreditCardPaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentMethod getSupportedMethod() {
        return PaymentMethod.CREDIT_CARD;
    }

    @Override
    public boolean processPayment(PaymentRequest request, Transaction transaction) {
        Map<String, String> details = request.getPaymentDetails();
        if (details == null || !details.containsKey("cardNumber") || !details.containsKey("cvv")) {
            return false; // Invalid details
        }
        
        // Simulate external payment gateway call (e.g., Stripe, Visa network)
        System.out.println("Processing Credit Card Payment for amount: " + request.getAmount());
        
        // Mocking successful validation and charge
        return true;
    }
}
