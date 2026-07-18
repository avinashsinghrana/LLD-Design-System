package com.brokerage.engine;

import com.brokerage.model.Order;

public interface OrderExecutionStrategy {
    void execute(Order order, OrderBook orderBook);
}
