package com.brokerage.repository;

import com.brokerage.model.Portfolio;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PortfolioRepository {
    private final Map<String, Portfolio> portfoliosByUserId = new ConcurrentHashMap<>();

    public void save(Portfolio portfolio) {
        portfoliosByUserId.put(portfolio.getUserId(), portfolio);
    }

    public Optional<Portfolio> findByUserId(String userId) {
        return Optional.ofNullable(portfoliosByUserId.get(userId));
    }
}
