package com.lld.stackoverflow.pattern.strategy;

import com.lld.stackoverflow.model.VoteType;
import com.lld.stackoverflow.model.Votable;

public class AnswerReputationStrategy implements ReputationStrategy {
    @Override
    public void updateReputation(Votable target, VoteType voteType) {
        int change = voteType == VoteType.UPVOTE ? 10 : -2;
        target.getAuthor().updateReputation(change);
    }
}
