package com.brokerage.service;

import com.brokerage.model.Order;

public interface OrderUpdateListener {
    void onOrderMatched(Order buyOrder, Order sellOrder, int quantity, java.math.BigDecimal price);
}
