//package com.example.lrucache.core;
//
//import java.util.Map;
//import java.util.concurrent.ConcurrentHashMap;
//import java.util.concurrent.locks.ReentrantLock;
//
//public class LRUCacheNew<K, V> {
//    private final int capacity;
//    private Map<K, Node<K, V>> cache;
//    private Node<K, V> head;
//    private Node<K, V> tail;
//
//    ReentrantLock lock = new ReentrantLock();
//
//    public LRUCacheNew(int capacity) {
//        this.capacity = capacity;
//        cache = new ConcurrentHashMap<>(capacity);
//        head = new Node<>();
//        tail = new Node<>();
//        head.next = tail;
//        tail.prev = head;
//    }
//
//    public V get(K key) {
//        lock.lock();
//        try {
//            Node<K, V> node = cache.get(key);
//            if (node == null) return null;
//            moveToHead(node);
//            return node.value;
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    public void put(K key, V value) {
//        lock.lock();
//        try {
//            Node<K, V> node = cache.get(key);
//            if (node == null) {
//                Node<K, V> newNode = new Node<>(key, value);
//                cache.put(key, newNode);
//                addNode(newNode);
//                if (cache.size() > capacity) {
//                    Node<K, V> lruNode = popTail();
//                    cache.remove(lruNode.key);
//                }
//            } else {
//                node.value = value;
//                moveToHead(node);
//            }
//        } finally {
//            lock.unlock();
//        }
//    }
//
//    private Node<K, V> popTail() {
//        Node<K, V> prev = tail.prev;
//        removeNode(prev);
//        return prev;
//    }
//
//    private void moveToHead(Node<K, V> node) {
//        removeNode(node);
//        addNode(node);
//    }
//
//    private void removeNode(Node<K, V> node) {
//        node.prev.next = node.next;
//        node.next.prev = node.prev;
//    }
//
//    private void addNode(Node<K, V> newNode) {
//        newNode.next = head.next;
//        newNode.prev = head;
//
//        head.next.prev = newNode;
//        head.next = newNode;
//    }
//
//}
