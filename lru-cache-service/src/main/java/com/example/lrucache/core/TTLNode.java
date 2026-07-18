package com.example.lrucache.core;

public class TTLNode<K, V> implements Comparable<TTLNode<K, V>> {
    K key;
    V value;
    long expiryTime;

    public TTLNode(K key, V value, long timeToLiveMillis) {
        this.key = key;
        this.value = value;
        this.expiryTime = System.currentTimeMillis() + timeToLiveMillis;
    }

    @Override
    public int compareTo(TTLNode<K, V> other) {
        return Long.compare(this.expiryTime, other.expiryTime);
    }
}