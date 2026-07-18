package com.lld.stackoverflow.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Answer implements Votable {
    private String id;
    private String content;
    private User author;
    private Question question;
    private LocalDateTime creationTime;
    private boolean isAccepted;
    private List<Comment> comments;
    private List<Vote> votes;

    public Answer(String content, User author, Question question) {
        this.id = UUID.randomUUID().toString();
        this.content = content;
        this.author = author;
        this.question = question;
        this.creationTime = LocalDateTime.now();
        this.isAccepted = false;
        this.comments = new ArrayList<>();
        this.votes = new ArrayList<>();
    }

    public void accept() {
        this.isAccepted = true;
    }

    public void addComment(Comment comment) {
        this.comments.add(comment);
    }

    @Override
    public void addVote(Vote vote) {
        this.votes.add(vote);
    }

    @Override
    public int getVoteCount() {
        return votes.stream().mapToInt(v -> v.getType().getValue()).sum();
    }

    @Override
    public List<Vote> getVotes() { return votes; }

    @Override
    public String getId() { return id; }

    @Override
    public User getAuthor() { return author; }

    public String getContent() { return content; }
    public Question getQuestion() { return question; }
    public LocalDateTime getCreationTime() { return creationTime; }
    public boolean isAccepted() { return isAccepted; }
    public List<Comment> getComments() { return comments; }
}
