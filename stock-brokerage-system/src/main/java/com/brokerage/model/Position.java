package com.brokerage.model;

import lombok.Data;
import lombok.Builder;

import java.math.BigDecimal;

@Data
@Builder
public class Position {
    private String stockSymbol;
    private int quantity;
    private BigDecimal averagePrice;
}
