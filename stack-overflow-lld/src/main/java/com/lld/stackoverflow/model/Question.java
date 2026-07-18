package com.lld.stackoverflow.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Question implements Votable {
    private String id;
    private String title;
    private String content;
    private User author;
    private LocalDateTime creationTime;
    private List<Tag> tags;
    private List<Answer> answers;
    private List<Comment> comments;
    private List<Vote> votes;

    // Builder Pattern
    public static class Builder {
        private String title;
        private String content;
        private User author;
        private List<Tag> tags = new ArrayList<>();

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder content(String content) {
            this.content = content;
            return this;
        }

        public Builder author(User author) {
            this.author = author;
            return this;
        }

        public Builder tags(List<Tag> tags) {
            this.tags = tags;
            return this;
        }

        public Question build() {
            return new Question(this);
        }
    }

    private Question(Builder builder) {
        this.id = UUID.randomUUID().toString();
        this.title = builder.title;
        this.content = builder.content;
        this.author = builder.author;
        this.tags = builder.tags;
        this.creationTime = LocalDateTime.now();
        this.answers = new ArrayList<>();
        this.comments = new ArrayList<>();
        this.votes = new ArrayList<>();
    }

    public void addAnswer(Answer answer) {
        this.answers.add(answer);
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

    public String getTitle() { return title; }
    public String getContent() { return content; }
    public LocalDateTime getCreationTime() { return creationTime; }
    public List<Tag> getTags() { return tags; }
    public List<Answer> getAnswers() { return answers; }
    public List<Comment> getComments() { return comments; }
}
