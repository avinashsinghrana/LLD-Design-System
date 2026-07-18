package com.example.paymentgateway.service;

import com.example.paymentgateway.factory.PaymentStrategyFactory;
import com.example.paymentgateway.model.PaymentRequest;
import com.example.paymentgateway.model.PaymentResponse;
import com.example.paymentgateway.model.PaymentStatus;
import com.example.paymentgateway.model.Transaction;
import com.example.paymentgateway.repository.TransactionRepository;
import com.example.paymentgateway.strategy.PaymentStrategy;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentStrategyFactory strategyFactory;
    private final TransactionRepository transactionRepository;

    public PaymentService(PaymentStrategyFactory strategyFactory, TransactionRepository transactionRepository) {
        this.strategyFactory = strategyFactory;
        this.transactionRepository = transactionRepository;
    }

    public PaymentResponse processPayment(PaymentRequest request) {
        String transactionId = UUID.randomUUID().toString();
        Transaction transaction = new Transaction(transactionId, request.getMerchantId(), request.getAmount(), request.getPaymentMethod());
        
        // Save initial pending state
        transactionRepository.save(transaction);

        try {
            PaymentStrategy strategy = strategyFactory.getStrategy(request.getPaymentMethod());
            boolean success = strategy.processPayment(request, transaction);

            if (success) {
                transaction.setStatus(PaymentStatus.SUCCESS);
            } else {
                transaction.setStatus(PaymentStatus.FAILED);
            }
        } catch (Exception e) {
            transaction.setStatus(PaymentStatus.FAILED);
            return new PaymentResponse(transactionId, PaymentStatus.FAILED, "System error: " + e.getMessage());
        } finally {
            transactionRepository.save(transaction); // Update final status
        }

        String message = transaction.getStatus() == PaymentStatus.SUCCESS ? "Payment processed successfully" : "Payment failed due to invalid details or decline";
        return new PaymentResponse(transactionId, transaction.getStatus(), message);
    }
    
    public Transaction getTransaction(String id) {
        return transactionRepository.findById(id).orElse(null);
    }
}
