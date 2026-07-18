package com.brokerage.repository;

import com.brokerage.model.Stock;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class StockRepository {
    private final Map<String, Stock> stocks = new ConcurrentHashMap<>();

    public void save(Stock stock) {
        stocks.put(stock.getSymbol(), stock);
    }

    public Optional<Stock> findBySymbol(String symbol) {
        return Optional.ofNullable(stocks.get(symbol));
    }
}
