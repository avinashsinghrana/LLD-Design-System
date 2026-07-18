package com.example.lrucache.core;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A thread-safe Least Recently Used (LRU) Cache implementation.
 * It uses a HashMap for O(1) lookups and a Doubly Linked List for O(1) additions/removals.
 */
public class LRUCache<K, V> {

    private final int capacity;
    private final Map<K, Node<K, V>> cache;
    
    // Dummy head and tail to simplify edge cases in linked list manipulation
    private final Node<K, V> head;
    private final Node<K, V> tail;
    
    // Lock for thread safety. Since 'get' modifies the linked list, 
    // it's effectively a write operation, so a standard ReentrantLock is used.
    private final ReentrantLock lock = new ReentrantLock();

    public LRUCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.capacity = capacity;
        this.cache = new HashMap<>(capacity);
        
        this.head = new Node<>();
        this.tail = new Node<>();
        this.head.next = this.tail;
        this.tail.prev = this.head;
    }

    /**
     * Retrieves the value associated with the key.
     * Moves the accessed node to the head (most recently used).
     */
    public V get(K key) {
        lock.lock();
        try {
            Node<K, V> node = cache.get(key);
            if (node == null) {
                return null;
            }
            // Move the accessed node to the front (Most Recently Used)
            moveToHead(node);
            return node.value;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Adds or updates a key-value pair.
     * If capacity is exceeded, evicts the least recently used node.
     */
    public void put(K key, V value) {
        lock.lock();
        try {
            Node<K, V> node = cache.get(key);

            if (node != null) {
                // Update existing node and move to head
                node.value = value;
                moveToHead(node);
            } else {
                // Add new node
                Node<K, V> newNode = new Node<>(key, value);
                cache.put(key, newNode);
                addNode(newNode);

                // Evict if capacity is exceeded
                if (cache.size() > capacity) {
                    Node<K, V> lruNode = popTail();
                    cache.remove(lruNode.key);
                }
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Always add the new node right after the dummy head.
     */
    private void addNode(Node<K, V> node) {
        node.prev = head;
        node.next = head.next;

        head.next.prev = node;
        head.next = node;
    }

    /**
     * Remove an existing node from the linked list.
     */
    private void removeNode(Node<K, V> node) {
        Node<K, V> prevNode = node.prev;
        Node<K, V> nextNode = node.next;

        prevNode.next = nextNode;
        nextNode.prev = prevNode;
    }

    /**
     * Move an existing node to the head (most recently used position).
     */
    private void moveToHead(Node<K, V> node) {
        removeNode(node);
        addNode(node);
    }

    /**
     * Pop the current tail (least recently used node).
     */
    private Node<K, V> popTail() {
        Node<K, V> res = tail.prev;
        removeNode(res);
        return res;
    }
    
    // Useful for testing/debugging
    public int size() {
        lock.lock();
        try {
            return cache.size();
        } finally {
            lock.unlock();
        }
    }
}
