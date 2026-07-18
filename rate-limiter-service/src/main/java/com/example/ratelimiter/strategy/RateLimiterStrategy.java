package com.example.ratelimiter.strategy;

/**
 * Strategy interface for different rate limiting algorithms.
 */
public interface RateLimiterStrategy {
    
    /**
     * Checks whether the request for a given key is allowed.
     *
     * @param key Identifies the client/user/IP making the request.
     * @return true if the request is allowed, false if rate limited.
     */
    boolean allowRequest(String key);
}
