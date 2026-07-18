package com.example.lrucache.controller;

import com.example.lrucache.service.CacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cache")
@RequiredArgsConstructor
public class CacheController {

    private final CacheService cacheService;

    // --- LRU Endpoints ---
    @PutMapping("/lru/{key}")
    public ResponseEntity<String> putLru(@PathVariable String key, @RequestParam String value) {
        cacheService.putLru(key, value);
        return ResponseEntity.ok("Successfully stored in LRU Cache [" + key + "=" + value + "]");
    }

    @GetMapping("/lru/{key}")
    public ResponseEntity<String> getLru(@PathVariable String key) {
        String value = cacheService.getLru(key);
        return value != null ? ResponseEntity.ok(value) : ResponseEntity.notFound().build();
    }

    // --- LFU Endpoints ---
    @PutMapping("/lfu/{key}")
    public ResponseEntity<String> putLfu(@PathVariable String key, @RequestParam String value) {
        cacheService.putLfu(key, value);
        return ResponseEntity.ok("Successfully stored in LFU Cache [" + key + "=" + value + "]");
    }

    @GetMapping("/lfu/{key}")
    public ResponseEntity<String> getLfu(@PathVariable String key) {
        String value = cacheService.getLfu(key);
        return value != null ? ResponseEntity.ok(value) : ResponseEntity.notFound().build();
    }

    // --- TTL Endpoints ---
    @PutMapping("/ttl/{key}")
    public ResponseEntity<String> putTtl(
            @PathVariable String key, 
            @RequestParam String value, 
            @RequestParam(defaultValue = "10000") long ttlMillis) { // Default 10 seconds
        cacheService.putTtl(key, value, ttlMillis);
        return ResponseEntity.ok("Successfully stored in TTL Cache [" + key + "=" + value + "] with TTL " + ttlMillis + "ms");
    }

    @GetMapping("/ttl/{key}")
    public ResponseEntity<String> getTtl(@PathVariable String key) {
        String value = cacheService.getTtl(key);
        return value != null ? ResponseEntity.ok(value) : ResponseEntity.notFound().build();
    }

    // --- Status Endpoint ---
    @GetMapping("/status")
    public ResponseEntity<String> getStatus() {
        return ResponseEntity.ok(cacheService.getStatus());
    }
}
