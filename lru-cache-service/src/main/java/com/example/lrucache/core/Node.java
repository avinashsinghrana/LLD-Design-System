package com.example.lrucache.core;

/**
 * Represents a generic node in a doubly linked list.
 */
public class Node<K, V> {
    public K key;
    public V value;
    public Node<K, V> prev;
    public Node<K, V> next;

    public Node() {}

    public Node(K key, V value) {
        this.key = key;
        this.value = value;
    }
}
