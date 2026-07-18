package com.brokerage.service;

import com.brokerage.engine.MatchingEngine;
import com.brokerage.model.Order;
import com.brokerage.model.OrderStatus;
import com.brokerage.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MatchingEngine matchingEngine;
    private final PortfolioService portfolioService;

    public OrderService(OrderRepository orderRepository, MatchingEngine matchingEngine, PortfolioService portfolioService) {
        this.orderRepository = orderRepository;
        this.matchingEngine = matchingEngine;
        this.portfolioService = portfolioService;
    }

    public Order placeOrder(Order order) {
        order.setOrderId(UUID.randomUUID().toString());
        order.setTimestamp(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setExecutedQuantity(0);

        // Pre-trade checks (Balance and Position verification)
        if (!portfolioService.verifyAndLockResources(order)) {
            order.setStatus(OrderStatus.REJECTED);
            orderRepository.save(order);
            return order;
        }

        orderRepository.save(order);

        // Process asynchronously or synchronously depending on the system design. 
        // We'll do synchronously here for LLD simplicity, but in real-life it's pushed to a Kafka queue.
        matchingEngine.processOrder(order);
        
        return order;
    }

    public Order getOrder(String orderId) {
        return orderRepository.findById(orderId).orElse(null);
    }
}
