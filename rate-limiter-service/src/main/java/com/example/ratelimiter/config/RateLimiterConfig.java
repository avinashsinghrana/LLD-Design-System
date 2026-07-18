package com.example.ratelimiter.config;

import com.example.ratelimiter.strategy.LeakyBucketStrategy;
import com.example.ratelimiter.strategy.RateLimiterStrategy;
import com.example.ratelimiter.strategy.TokenBucketStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RateLimiterConfig {

    @Bean
    public RateLimiterStrategy rateLimiterStrategy() {
        // Here we can decide which algorithm to use. 
        // Example: Token Bucket with max 10 tokens, refilling 2 tokens every 1000ms.
//        return new TokenBucketStrategy(2, 1, 1000);
        return new LeakyBucketStrategy(2, 1);

        // Alternative:
        // return new SlidingWindowLogStrategy(5, 1000);
        // return new LeakyBucketStrategy(10, 2);
    }
}
