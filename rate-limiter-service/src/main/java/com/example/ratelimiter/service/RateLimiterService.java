package com.example.ratelimiter.service;

import com.example.ratelimiter.strategy.RateLimiterStrategy;
import org.springframework.stereotype.Service;

@Service
public class RateLimiterService {

    private final RateLimiterStrategy rateLimiterStrategy;

    // Injecting a specific strategy. In a real app, this could be configured via application properties 
    // or factory to dynamically choose the algorithm.
    public RateLimiterService(RateLimiterStrategy rateLimiterStrategy) {
        this.rateLimiterStrategy = rateLimiterStrategy;
    }

    public boolean isAllowed(String clientId) {
        return rateLimiterStrategy.allowRequest(clientId);
    }
}
