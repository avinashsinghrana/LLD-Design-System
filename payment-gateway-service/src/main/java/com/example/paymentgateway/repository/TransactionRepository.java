package com.example.paymentgateway.repository;

import com.example.paymentgateway.model.Transaction;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

@Repository
public class TransactionRepository {
    
    // In-memory thread-safe store
    private final Map<String, Transaction> db = new ConcurrentHashMap<>();

    public Transaction save(Transaction transaction) {
        db.put(transaction.getTransactionId(), transaction);
        return transaction;
    }

    public Optional<Transaction> findById(String transactionId) {
        return Optional.ofNullable(db.get(transactionId));
    }
    
    public List<Transaction> findAll() {
        return new ArrayList<>(db.values());
    }
}
