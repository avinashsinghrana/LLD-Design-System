package com.lld.stackoverflow.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Comment {
    private String id;
    private String content;
    private User author;
    private LocalDateTime creationTime;

    public Comment(String content, User author) {
        this.id = UUID.randomUUID().toString();
        this.content = content;
        this.author = author;
        this.creationTime = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getContent() { return content; }
    public User getAuthor() { return author; }
    public LocalDateTime getCreationTime() { return creationTime; }
}
