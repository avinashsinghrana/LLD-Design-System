package com.example.ratelimiter.strategy;

import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class SlidingWindowLogStrategy implements RateLimiterStrategy {

    private final int maxRequests;
    private final long windowSizeMillis;

    private final Map<String, Queue<Long>> clientLogs = new ConcurrentHashMap<>();

    public SlidingWindowLogStrategy(int maxRequests, long windowSizeMillis) {
        this.maxRequests = maxRequests;
        this.windowSizeMillis = windowSizeMillis;
    }

    @Override
    public boolean allowRequest(String key) {
        long currentTime = System.currentTimeMillis();
        Queue<Long> log = clientLogs.computeIfAbsent(key, k -> new ConcurrentLinkedQueue<>());

        synchronized (log) {
            // Remove outdated timestamps
            while (!log.isEmpty() && currentTime - log.peek() > windowSizeMillis) {
                log.poll();
            }

            // Check if within limit
            if (log.size() < maxRequests) {
                log.offer(currentTime);
                return true;
            }
            return false;
        }
    }
}
