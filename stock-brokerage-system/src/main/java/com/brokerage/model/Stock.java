package com.brokerage.model;

import lombok.Data;
import lombok.Builder;

import java.math.BigDecimal;

@Data
@Builder
public class Stock {
    private String symbol;
    private String name;
    private BigDecimal currentPrice;
}
