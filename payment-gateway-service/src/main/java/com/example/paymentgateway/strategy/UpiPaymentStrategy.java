package com.example.paymentgateway.strategy;

import com.example.paymentgateway.model.PaymentMethod;
import com.example.paymentgateway.model.PaymentRequest;
import com.example.paymentgateway.model.Transaction;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class UpiPaymentStrategy implements PaymentStrategy {

    @Override
    public PaymentMethod getSupportedMethod() {
        return PaymentMethod.UPI;
    }

    @Override
    public boolean processPayment(PaymentRequest request, Transaction transaction) {
        Map<String, String> details = request.getPaymentDetails();
        if (details == null || !details.containsKey("upiId")) {
            return false; // Invalid details
        }
        
        // Simulate external UPI provider call (e.g., NPCI network)
        System.out.println("Processing UPI Payment for ID: " + details.get("upiId") + " Amount: " + request.getAmount());
        
        // Mocking successful validation and charge
        return true;
    }
}
