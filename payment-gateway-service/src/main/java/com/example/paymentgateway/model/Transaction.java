package com.example.paymentgateway.model;

import java.time.LocalDateTime;

public class Transaction {
    private String transactionId;
    private String merchantId;
    private double amount;
    private PaymentMethod method;
    private PaymentStatus status;
    private LocalDateTime timestamp;

    public Transaction(String transactionId, String merchantId, double amount, PaymentMethod method) {
        this.transactionId = transactionId;
        this.merchantId = merchantId;
        this.amount = amount;
        this.method = method;
        this.status = PaymentStatus.PENDING;
        this.timestamp = LocalDateTime.now();
    }

    public String getTransactionId() { return transactionId; }
    public String getMerchantId() { return merchantId; }
    public double getAmount() { return amount; }
    public PaymentMethod getMethod() { return method; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
