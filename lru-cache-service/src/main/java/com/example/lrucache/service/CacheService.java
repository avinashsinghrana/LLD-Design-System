package com.example.lrucache.service;

import com.example.lrucache.core.LFUCache;
import com.example.lrucache.core.LRUCache;
import com.example.lrucache.core.TTLCache;
import org.springframework.stereotype.Service;

@Service
public class CacheService {

    // Initialize all three caches with a capacity of 3 for easy testing
    private final LRUCache<String, String> lruCache = new LRUCache<>(3);
    private final LFUCache<String, String> lfuCache = new LFUCache<>(3);
    private final TTLCache<String, String> ttlCache = new TTLCache<>(3);

    // --- LRU Operations ---
    public void putLru(String key, String value) {
        System.out.println("[LRU] Adding: [" + key + "=" + value + "]");
        lruCache.put(key, value);
    }

    public String getLru(String key) {
        return lruCache.get(key);
    }

    // --- LFU Operations ---
    public void putLfu(String key, String value) {
        System.out.println("[LFU] Adding: [" + key + "=" + value + "]");
        lfuCache.put(key, value);
    }

    public String getLfu(String key) {
        return lfuCache.get(key);
    }

    // --- TTL Operations ---
    public void putTtl(String key, String value, long ttlMillis) {
        System.out.println("[TTL] Adding: [" + key + "=" + value + "] (Expires in " + ttlMillis + "ms)");
        ttlCache.put(key, value, ttlMillis);
    }

    public String getTtl(String key) {
        return ttlCache.get(key);
    }

    // --- Status ---
    public String getStatus() {
        return String.format(
            "Cache Status (Max Capacity 3): LRU=%d, LFU=%d, TTL=%d",
            lruCache.size(), lfuCache.size(), ttlCache.size()
        );
    }
}
