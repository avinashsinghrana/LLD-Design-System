package com.example.lrucache.core;

/**
 * A Doubly Linked List specifically tailored for caching mechanisms.
 * Provides O(1) additions to the head and O(1) removals.
 */
public class DoublyLinkedList<K, V> {

    // We use the existing Node class, but it needs a frequency field for LFU.
    // To avoid modifying the LRU Node and breaking it, we'll define an inner node type here,
    // or we can just use a specialized list for LFU.
    // Let's create a specialized node for LFU inside this package.

    private final LFUNode<K, V> head;
    private final LFUNode<K, V> tail;
    private int size;

    public DoublyLinkedList() {
        this.head = new LFUNode<>(null, null);
        this.tail = new LFUNode<>(null, null);
        this.head.next = this.tail;
        this.tail.prev = this.head;
        this.size = 0;
    }

    /**
     * Adds a node right after the dummy head (Most Recently Used in this frequency list).
     */
    public void addFirst(LFUNode<K, V> node) {
        node.prev = head;
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
        size++;
    }

    /**
     * Removes a specific node from the list.
     */
    public void remove(LFUNode<K, V> node) {
        LFUNode<K, V> prevNode = node.prev;
        LFUNode<K, V> nextNode = node.next;
        prevNode.next = nextNode;
        nextNode.prev = prevNode;
        size--;
    }

    /**
     * Removes and returns the last real node (Least Recently Used in this frequency list).
     */
    public LFUNode<K, V> removeLast() {
        if (size > 0) {
            LFUNode<K, V> nodeToRemove = tail.prev;
            remove(nodeToRemove);
            return nodeToRemove;
        }
        return null;
    }

    public int getSize() {
        return size;
    }
}
