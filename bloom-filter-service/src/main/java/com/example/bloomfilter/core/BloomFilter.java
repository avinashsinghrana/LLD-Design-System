package com.example.bloomfilter.core;

public class BloomFilter {
    private final BloomFilterConfig config;
    private final BitArray bitArray;
    private final HashStrategy hashStrategy;

    private BloomFilter(BloomFilterConfig config, HashStrategy hashStrategy) {
        this.config = config;
        this.bitArray = new BitArray(config.getBitArraySize());
        this.hashStrategy = hashStrategy;
    }

    public BloomFilterConfig getConfig() {
        return config;
    }

    // Synchronized to ensure all k bits are set atomically
    public synchronized void add(String element) {
        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null");
        }

        for (int i = 0; i < config.getNumHashFunctions(); i++) {
            int position = hashStrategy.hash(element, i, config.getBitArraySize());
            bitArray.set(position);
        }
    }

    // Synchronized to ensure consistent reads across all k positions
    public synchronized boolean mightContain(String element) {
        if (element == null) {
            throw new IllegalArgumentException("Element cannot be null");
        }

        for (int i = 0; i < config.getNumHashFunctions(); i++) {
            int position = hashStrategy.hash(element, i, config.getBitArraySize());
            if (!bitArray.get(position)) {
                return false;
            }
        }
        return true;
    }

    public synchronized void clear() {
        bitArray.clear();
    }

    public static class Builder {
        private final int expectedElements;
        private double falsePositiveRate = 0.01;
        private HashStrategy hashStrategy = new MurmurHashStrategy();

        public Builder(int expectedElements) {
            if (expectedElements <= 0) {
                throw new IllegalArgumentException("Expected elements must be positive");
            }
            this.expectedElements = expectedElements;
        }

        public Builder falsePositiveRate(double rate) {
            if (rate <= 0 || rate >= 1) {
                throw new IllegalArgumentException("False positive rate must be between 0 and 1");
            }
            this.falsePositiveRate = rate;
            return this;
        }

        public Builder hashStrategy(HashStrategy strategy) {
            if (strategy == null) {
                throw new IllegalArgumentException("Hash strategy cannot be null");
            }
            this.hashStrategy = strategy;
            return this;
        }

        public BloomFilter build() {
            BloomFilterConfig config = new BloomFilterConfig(expectedElements, falsePositiveRate);
            return new BloomFilter(config, hashStrategy);
        }
    }
}
