package com.brokerage.model;

import lombok.Data;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
@Builder
public class Portfolio {
    private String portfolioId;
    private String userId;
    // Map of stock symbol to position
    @Builder.Default
    private Map<String, Position> positions = new ConcurrentHashMap<>();
    private BigDecimal availableBalance;
}
