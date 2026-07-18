package com.brokerage.engine;

import com.brokerage.model.Order;
import com.brokerage.model.OrderSide;
import com.brokerage.model.OrderStatus;
import com.brokerage.service.OrderUpdateListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.PriorityQueue;

@Component
public class MarketOrderExecutionStrategy implements OrderExecutionStrategy {

    private final List<OrderUpdateListener> listeners;

    public MarketOrderExecutionStrategy(List<OrderUpdateListener> listeners) {
        this.listeners = listeners;
    }

    @Override
    public void execute(Order newOrder, OrderBook orderBook) {
        PriorityQueue<Order> oppositeOrders = newOrder.getSide() == OrderSide.BUY 
                ? orderBook.getSellOrders() : orderBook.getBuyOrders();

        while (!oppositeOrders.isEmpty() && newOrder.getExecutedQuantity() < newOrder.getQuantity()) {
            Order topOrder = oppositeOrders.peek();

            int newOrderRemaining = newOrder.getQuantity() - newOrder.getExecutedQuantity();
            int topOrderRemaining = topOrder.getQuantity() - topOrder.getExecutedQuantity();
            int tradeQuantity = Math.min(newOrderRemaining, topOrderRemaining);
            
            // For market order, trade price is the resting order's limit price
            BigDecimal tradePrice = topOrder.getPrice();

            // Execute trade
            newOrder.setExecutedQuantity(newOrder.getExecutedQuantity() + tradeQuantity);
            topOrder.setExecutedQuantity(topOrder.getExecutedQuantity() + tradeQuantity);

            updateOrderStatus(newOrder);
            updateOrderStatus(topOrder);

            // Notify listeners
            for (OrderUpdateListener listener : listeners) {
                if (newOrder.getSide() == OrderSide.BUY) {
                    listener.onOrderMatched(newOrder, topOrder, tradeQuantity, tradePrice);
                } else {
                    listener.onOrderMatched(topOrder, newOrder, tradeQuantity, tradePrice);
                }
            }

            if (topOrder.getStatus() == OrderStatus.EXECUTED) {
                oppositeOrders.poll(); // Remove fully executed order from the book
            }
        }
        
        // Market orders that cannot be fully executed immediately are usually cancelled for the remainder.
        if (newOrder.getExecutedQuantity() < newOrder.getQuantity()) {
             newOrder.setStatus(OrderStatus.CANCELLED); // Remaining cancelled
        }
    }

    private void updateOrderStatus(Order order) {
        if (order.getExecutedQuantity() == order.getQuantity()) {
            order.setStatus(OrderStatus.EXECUTED);
        } else if (order.getExecutedQuantity() > 0) {
            order.setStatus(OrderStatus.PARTIALLY_EXECUTED);
        }
    }
}
