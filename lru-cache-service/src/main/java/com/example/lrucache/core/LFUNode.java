package com.example.lrucache.core;

public class LFUNode<K, V> {
    K key;
    V value;
    int frequency;
    LFUNode<K, V> prev;
    LFUNode<K, V> next;

    public LFUNode(K key, V value) {
        this.key = key;
        this.value = value;
        this.frequency = 1; // New nodes always start with a frequency of 1
    }
}