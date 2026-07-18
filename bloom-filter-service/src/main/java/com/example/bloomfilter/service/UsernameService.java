package com.example.bloomfilter.service;

import com.example.bloomfilter.core.BloomFilter;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UsernameService {

    private final BloomFilter bloomFilter;
    
    // Simulating a database for usernames
    private final Map<String, Boolean> database = new ConcurrentHashMap<>();

    public UsernameService() {
        // Initialize Bloom Filter with Builder pattern
        this.bloomFilter = new BloomFilter.Builder(100000)
                .falsePositiveRate(0.01)
                // .hashStrategy(...) // Defaults to MurmurHashStrategy
                .build();
    }

    /**
     * Registers a new username.
     * Adds it to the database and then to the Bloom Filter.
     */
    public boolean registerUsername(String username) {
        String lowerCaseUsername = username.toLowerCase();
        
        if (database.containsKey(lowerCaseUsername)) {
            return false; // Username already taken
        }

        database.put(lowerCaseUsername, true);
        
        // Add to Bloom Filter after successful DB insert
        bloomFilter.add(lowerCaseUsername);
        
        return true;
    }

    /**
     * Checks if a username is available.
     * First checks the Bloom Filter for a fast negative response.
     * If Bloom Filter says it might be present, falls back to the DB to confirm.
     */
    public boolean isUsernameAvailable(String username) {
        String lowerCaseUsername = username.toLowerCase();

        // 1. Check Bloom Filter
        if (!bloomFilter.mightContain(lowerCaseUsername)) {
            // Bloom Filter says it's NOT present.
            System.out.println("[Bloom Filter] Fast return: Username '" + username + "' is definitely available.");
            return true;
        }

        // 2. Fallback to Database
        System.out.println("[Bloom Filter] Possible hit (or false positive). Falling back to Database for '" + username + "'.");
        
        boolean existsInDb = database.containsKey(lowerCaseUsername);
        
        return !existsInDb; // Available if NOT in DB
    }
}
