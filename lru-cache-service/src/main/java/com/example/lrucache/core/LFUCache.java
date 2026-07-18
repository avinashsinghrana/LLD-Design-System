package com.example.lrucache.core;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A thread-safe Least Frequently Used (LFU) Cache implementation.
 * Achieves O(1) time complexity for get and put operations using two HashMaps and Doubly Linked Lists.
 */
public class LFUCache<K, V> {

    private final int capacity;
    private int minFrequency;
    
    // Maps a key to its specific node
    private final Map<K, LFUNode<K, V>> keyToNode;
    
    // Maps a frequency count to a Doubly Linked List of nodes that have that frequency.
    // The list itself acts as an LRU cache for ties (elements with the same frequency).
    private final Map<Integer, DoublyLinkedList<K, V>> frequencyToList;
    
    private final ReentrantLock lock = new ReentrantLock();

    public LFUCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.capacity = capacity;
        this.minFrequency = 0;
        this.keyToNode = new HashMap<>();
        this.frequencyToList = new HashMap<>();
    }

    /**
     * Retrieves the value associated with the key.
     * Increases the access frequency of the key.
     */
    public V get(K key) {
        lock.lock();
        try {
            if (!keyToNode.containsKey(key)) {
                return null;
            }

            LFUNode<K, V> node = keyToNode.get(key);
            updateNodeFrequency(node);
            
            return node.value;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Adds or updates a key-value pair.
     * If capacity is exceeded, evicts the Least Frequently Used node.
     * If there's a tie, evicts the Least Recently Used node among them.
     */
    public void put(K key, V value) {
        lock.lock();
        try {
            if (capacity == 0) return;

            if (keyToNode.containsKey(key)) {
                // Update existing node
                LFUNode<K, V> node = keyToNode.get(key);
                node.value = value;
                updateNodeFrequency(node);
            } else {
                // Evict if at capacity
                if (keyToNode.size() >= capacity) {
                    DoublyLinkedList<K, V> minFreqList = frequencyToList.get(minFrequency);
                    // Remove the LRU node from the minimum frequency list
                    LFUNode<K, V> nodeToRemove = minFreqList.removeLast();
                    keyToNode.remove(nodeToRemove.key);
                }

                // Add new node
                LFUNode<K, V> newNode = new LFUNode<>(key, value);
                keyToNode.put(key, newNode);
                
                // New nodes always have a frequency of 1
                minFrequency = 1;
                frequencyToList.computeIfAbsent(1, k -> new DoublyLinkedList<>()).addFirst(newNode);
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Helper method to promote a node to the next frequency list.
     */
    private void updateNodeFrequency(LFUNode<K, V> node) {
        int currentFreq = node.frequency;
        
        // 1. Remove from current frequency list
        DoublyLinkedList<K, V> currentList = frequencyToList.get(currentFreq);
        currentList.remove(node);
        
        // 2. If we just emptied the list representing the minFrequency, increment minFrequency
        if (currentFreq == minFrequency && currentList.getSize() == 0) {
            minFrequency++;
        }
        
        // 3. Increment node's frequency and add to the new list
        node.frequency++;
        frequencyToList.computeIfAbsent(node.frequency, k -> new DoublyLinkedList<>()).addFirst(node);
    }
    
    public int size() {
        lock.lock();
        try {
            return keyToNode.size();
        } finally {
            lock.unlock();
        }
    }
}
