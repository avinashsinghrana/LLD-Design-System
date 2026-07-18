package com.example.bloomfilter.core;

public interface HashStrategy {
    int hash(String element, int seed, int bitArraySize);
}
