package com.spotify.lld.model;

import com.spotify.lld.pattern.observer.Observer;

public class User implements Observer {
    private String id;
    private String name;
    private SubscriptionType subscriptionType;

    public User(String id, String name, SubscriptionType subscriptionType) {
        this.id = id;
        this.name = name;
        this.subscriptionType = subscriptionType;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public SubscriptionType getSubscriptionType() { return subscriptionType; }

    @Override
    public void update(String message) {
        // Observer pattern implementation
        System.out.println("Notification for User [" + name + "]: " + message);
    }
}
