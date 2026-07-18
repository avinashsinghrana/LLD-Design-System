package com.brokerage.service;

import com.brokerage.model.*;
import com.brokerage.repository.PortfolioRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class PortfolioService implements OrderUpdateListener {

    private final PortfolioRepository portfolioRepository;

    public PortfolioService(PortfolioRepository portfolioRepository) {
        this.portfolioRepository = portfolioRepository;
    }

    public boolean verifyAndLockResources(Order order) {
        Optional<Portfolio> portfolioOpt = portfolioRepository.findByUserId(order.getUserId());
        if (portfolioOpt.isEmpty()) return false;

        Portfolio portfolio = portfolioOpt.get();

        synchronized (portfolio) {
            if (order.getSide() == OrderSide.BUY) {
                // Approximate required balance for MARKET orders using a fallback if price is null, 
                // but for LLD let's assume limit price or a max possible price. 
                // Here we will just handle limit orders accurately, market orders might need margin.
                BigDecimal priceToLock = order.getType() == OrderType.LIMIT ? order.getPrice() : BigDecimal.valueOf(999999); 
                BigDecimal totalCost = priceToLock.multiply(BigDecimal.valueOf(order.getQuantity()));
                
                if (portfolio.getAvailableBalance().compareTo(totalCost) >= 0) {
                    // Lock funds (deduct from available)
                    portfolio.setAvailableBalance(portfolio.getAvailableBalance().subtract(totalCost));
                    return true;
                }
                return false;
            } else {
                // Sell order
                Position position = portfolio.getPositions().get(order.getStockSymbol());
                if (position != null && position.getQuantity() >= order.getQuantity()) {
                    // Lock shares
                    position.setQuantity(position.getQuantity() - order.getQuantity());
                    return true;
                }
                return false;
            }
        }
    }

    @Override
    public void onOrderMatched(Order buyOrder, Order sellOrder, int quantity, BigDecimal price) {
        // Handle Buyer updates
        updateBuyerPortfolio(buyOrder, quantity, price);
        // Handle Seller updates
        updateSellerPortfolio(sellOrder, quantity, price);
    }

    private void updateBuyerPortfolio(Order buyOrder, int quantity, BigDecimal price) {
        portfolioRepository.findByUserId(buyOrder.getUserId()).ifPresent(portfolio -> {
            synchronized (portfolio) {
                BigDecimal tradeValue = price.multiply(BigDecimal.valueOf(quantity));
                
                // If it was a limit order, we locked more funds if limit price > execution price, unlock diff
                if (buyOrder.getType() == OrderType.LIMIT) {
                    BigDecimal lockedValue = buyOrder.getPrice().multiply(BigDecimal.valueOf(quantity));
                    BigDecimal refund = lockedValue.subtract(tradeValue);
                    if (refund.compareTo(BigDecimal.ZERO) > 0) {
                        portfolio.setAvailableBalance(portfolio.getAvailableBalance().add(refund));
                    }
                }
                
                // Add shares to position
                Position position = portfolio.getPositions().getOrDefault(buyOrder.getStockSymbol(), 
                        Position.builder().stockSymbol(buyOrder.getStockSymbol()).quantity(0).averagePrice(BigDecimal.ZERO).build());
                
                // recalculate average price
                BigDecimal totalCost = position.getAveragePrice().multiply(BigDecimal.valueOf(position.getQuantity())).add(tradeValue);
                int newQuantity = position.getQuantity() + quantity;
                position.setQuantity(newQuantity);
                position.setAveragePrice(totalCost.divide(BigDecimal.valueOf(newQuantity), 2, java.math.RoundingMode.HALF_UP));
                
                portfolio.getPositions().put(buyOrder.getStockSymbol(), position);
            }
        });
    }

    private void updateSellerPortfolio(Order sellOrder, int quantity, BigDecimal price) {
        portfolioRepository.findByUserId(sellOrder.getUserId()).ifPresent(portfolio -> {
            synchronized (portfolio) {
                BigDecimal tradeValue = price.multiply(BigDecimal.valueOf(quantity));
                
                // Add funds to balance
                portfolio.setAvailableBalance(portfolio.getAvailableBalance().add(tradeValue));
                
                // Note: Shares were already locked (deducted) during verifyAndLockResources
                // So we don't need to deduct them again here.
                
                // If the sell order gets cancelled later, we need to return locked shares - that would be handled in a cancellation flow.
            }
        });
    }
}
