package com.brokerage.model;

import lombok.Data;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class Order {
    private String orderId;
    private String userId;
    private String stockSymbol;
    private OrderType type;
    private OrderSide side;
    private int quantity;
    private int executedQuantity;
    private BigDecimal price; // For LIMIT orders
    private OrderStatus status;
    private LocalDateTime timestamp;
}
