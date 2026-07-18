package com.brokerage.engine;

import com.brokerage.model.Order;
import lombok.Getter;

import java.util.Comparator;
import java.util.PriorityQueue;

@Getter
public class OrderBook {
    private final String stockSymbol;

    // Max heap for buy orders (highest price first, then earliest timestamp)
    private final PriorityQueue<Order> buyOrders;
    
    // Min heap for sell orders (lowest price first, then earliest timestamp)
    private final PriorityQueue<Order> sellOrders;

    public OrderBook(String stockSymbol) {
        this.stockSymbol = stockSymbol;
        this.buyOrders = new PriorityQueue<>(
                Comparator.comparing(Order::getPrice).reversed()
                          .thenComparing(Order::getTimestamp)
        );
        this.sellOrders = new PriorityQueue<>(
                Comparator.comparing(Order::getPrice)
                          .thenComparing(Order::getTimestamp)
        );
    }

    public void addOrder(Order order) {
        switch (order.getSide()) {
            case BUY -> buyOrders.add(order);
            case SELL -> sellOrders.add(order);
        }
    }
    
    public void removeOrder(Order order) {
        switch (order.getSide()) {
            case BUY -> buyOrders.remove(order);
            case SELL -> sellOrders.remove(order);
        }
    }
}
