package com.example.ratelimiter.strategy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LeakyBucketStrategy implements RateLimiterStrategy {

    private final long capacity;
    private final long leakRatePerSecond;

    private final Map<String, LeakyBucket> buckets = new ConcurrentHashMap<>();

    public LeakyBucketStrategy(long capacity, long leakRatePerSecond) {
        this.capacity = capacity;
        this.leakRatePerSecond = leakRatePerSecond;
    }

    @Override
    public boolean allowRequest(String key) {
        LeakyBucket bucket = buckets.computeIfAbsent(key, k -> new LeakyBucket(capacity));
        return bucket.tryAdd();
    }

    private class LeakyBucket {
        private long water;
        private long lastLeakTimestamp;

        public LeakyBucket(long capacity) {
            this.water = 0;
            this.lastLeakTimestamp = System.currentTimeMillis();
        }

        public synchronized boolean tryAdd() {
            leak();
            if (water < capacity) {
                water++;
                return true;
            }
            return false;
        }

        private void leak() {
            long now = System.currentTimeMillis();
            long elapsedTime = now - lastLeakTimestamp;
            
            long waterToLeak = (elapsedTime * leakRatePerSecond) / 1000;
            if (waterToLeak > 0) {
                water = Math.max(0, water - waterToLeak);
                lastLeakTimestamp = now;
            }
        }
    }
}
