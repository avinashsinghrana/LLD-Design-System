package com.lld.stackoverflow.model;

import java.util.UUID;

public class Vote {
    private String id;
    private User voter;
    private VoteType type;

    public Vote(User voter, VoteType type) {
        this.id = UUID.randomUUID().toString();
        this.voter = voter;
        this.type = type;
    }

    public String getId() { return id; }
    public User getVoter() { return voter; }
    public VoteType getType() { return type; }
}
