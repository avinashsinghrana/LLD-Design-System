package com.lld.stackoverflow.pattern.strategy;

import com.lld.stackoverflow.model.VoteType;
import com.lld.stackoverflow.model.Votable;

public class QuestionReputationStrategy implements ReputationStrategy {
    @Override
    public void updateReputation(Votable target, VoteType voteType) {
        int change = voteType == VoteType.UPVOTE ? 5 : -2;
        target.getAuthor().updateReputation(change);
    }
}
