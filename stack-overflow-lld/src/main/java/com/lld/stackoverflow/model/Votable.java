package com.lld.stackoverflow.model;

import java.util.List;

public interface Votable {
    String getId();
    User getAuthor();
    int getVoteCount();
    void addVote(Vote vote);
    List<Vote> getVotes();
}
