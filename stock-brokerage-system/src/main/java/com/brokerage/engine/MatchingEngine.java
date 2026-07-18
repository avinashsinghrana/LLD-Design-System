package com.brokerage.engine;

import com.brokerage.model.Order;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class MatchingEngine {

    private final Map<String, OrderBook> orderBooks = new ConcurrentHashMap<>();
    private final Map<String, Lock> stockLocks = new ConcurrentHashMap<>();
    
    private final LimitOrderExecutionStrategy limitOrderStrategy;
    private final MarketOrderExecutionStrategy marketOrderStrategy;

    public MatchingEngine(LimitOrderExecutionStrategy limitOrderStrategy, MarketOrderExecutionStrategy marketOrderStrategy) {
        this.limitOrderStrategy = limitOrderStrategy;
        this.marketOrderStrategy = marketOrderStrategy;
    }

    public void processOrder(Order order) {
        String stockSymbol = order.getStockSymbol();
        orderBooks.putIfAbsent(stockSymbol, new OrderBook(stockSymbol));
        stockLocks.putIfAbsent(stockSymbol, new ReentrantLock());

        Lock lock = stockLocks.get(stockSymbol);
        lock.lock();
        try {
            OrderBook orderBook = orderBooks.get(stockSymbol);
            
            switch (order.getType()) {
                case LIMIT -> limitOrderStrategy.execute(order, orderBook);
                case MARKET -> marketOrderStrategy.execute(order, orderBook);
            }
        } finally {
            lock.unlock();
        }
    }
}
