package com.example.lrucache.core;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A Time-To-Live (TTL) Cache implementation.
 * Items automatically expire after a specified duration.
 * Uses a Min-Heap (PriorityQueue) to efficiently find and evict expired items.
 */
public class TTLCache<K, V> {

    private final int capacity;
    private final Map<K, TTLNode<K, V>> cache;
    
    // Min-Heap ordered by expiryTime. The soonest-to-expire item is always at the top.
    private final PriorityQueue<TTLNode<K, V>> expiryQueue;
    
    private final ReentrantLock lock = new ReentrantLock();

    public TTLCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.capacity = capacity;
        this.cache = new HashMap<>();
        this.expiryQueue = new PriorityQueue<>();
    }

    /**
     * Retrieves the value. Returns null if expired or missing.
     */
    public V get(K key) {
        lock.lock();
        try {
            TTLNode<K, V> node = cache.get(key);
            if (node == null) {
                return null;
            }

            // Lazy Expiration: Check if it has expired upon access
            if (System.currentTimeMillis() > node.expiryTime) {
                cache.remove(key);
                expiryQueue.remove(node);
                return null;
            }

            return node.value;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Adds an item with a specific Time-To-Live in milliseconds.
     */
    public void put(K key, V value, long timeToLiveMillis) {
        lock.lock();
        try {
            // First, proactively clean up any already expired items to free up space
            cleanupExpired();

            if (cache.containsKey(key)) {
                // Update existing
                TTLNode<K, V> existingNode = cache.get(key);
                expiryQueue.remove(existingNode); // O(N) removal from PQ, but necessary for updates
                
                existingNode.value = value;
                existingNode.expiryTime = System.currentTimeMillis() + timeToLiveMillis;
                
                expiryQueue.offer(existingNode);
            } else {
                // Evict if we are at capacity (even after cleanup)
                if (cache.size() >= capacity) {
                    // Evict the item that expires soonest (O(log N))
                    TTLNode<K, V> nodeToEvict = expiryQueue.poll();
                    if (nodeToEvict != null) {
                        cache.remove(nodeToEvict.key);
                    }
                }

                // Add new
                TTLNode<K, V> newNode = new TTLNode<>(key, value, timeToLiveMillis);
                cache.put(key, newNode);
                expiryQueue.offer(newNode);
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Proactively removes all items that have already expired.
     */
    private void cleanupExpired() {
        long currentTime = System.currentTimeMillis();
        // Keep polling the top of the heap as long as the expiryTime has passed
        while (!expiryQueue.isEmpty() && expiryQueue.peek().expiryTime <= currentTime) {
            TTLNode<K, V> expiredNode = expiryQueue.poll();
            cache.remove(expiredNode.key);
        }
    }

    public int size() {
        lock.lock();
        try {
            cleanupExpired(); // Clean before returning size for accuracy
            return cache.size();
        } finally {
            lock.unlock();
        }
    }
}
