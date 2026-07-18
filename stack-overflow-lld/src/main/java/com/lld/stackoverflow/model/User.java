package com.lld.stackoverflow.model;

import java.util.UUID;

public class User {
    private String id;
    private String username;
    private String email;
    private int reputation;

    public User(String username, String email) {
        this.id = UUID.randomUUID().toString();
        this.username = username;
        this.email = email;
        this.reputation = 0;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public int getReputation() { return reputation; }

    public void updateReputation(int change) {
        this.reputation += change;
    }
}
