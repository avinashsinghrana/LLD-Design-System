package com.example.ratelimiter.strategy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TokenBucketStrategy implements RateLimiterStrategy {

    private final long capacity;
    private final long refillTokens;
    private final long refillIntervalMillis;

    // Concurrent hash map to store buckets for each key.
    private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();

    public TokenBucketStrategy(long capacity, long refillTokens, long refillIntervalMillis) {
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillIntervalMillis = refillIntervalMillis;
    }

    @Override
    public boolean allowRequest(String key) {
        TokenBucket bucket = buckets.computeIfAbsent(key, k -> new TokenBucket(capacity));
        return bucket.tryConsume();
    }

    private class TokenBucket {
        private long tokens;
        private long lastRefillTimestamp;

        public TokenBucket(long maxTokens) {
            this.tokens = maxTokens;
            this.lastRefillTimestamp = System.currentTimeMillis();
        }

        public synchronized boolean tryConsume() {
            refill();
            if (tokens > 0) {
                tokens--;
                return true;
            }
            return false;
        }

        private void refill() {
            long now = System.currentTimeMillis();
            long elapsedTime = now - lastRefillTimestamp;
            
            if (elapsedTime > refillIntervalMillis) {
                long periods = elapsedTime / refillIntervalMillis;
                long tokensToAdd = periods * refillTokens;
                
                tokens = Math.min(capacity, tokens + tokensToAdd);
                lastRefillTimestamp += periods * refillIntervalMillis;
            }
        }
    }
}
