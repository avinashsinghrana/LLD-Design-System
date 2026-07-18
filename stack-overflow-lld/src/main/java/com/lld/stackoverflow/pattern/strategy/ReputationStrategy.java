package com.lld.stackoverflow.pattern.strategy;

import com.lld.stackoverflow.model.VoteType;
import com.lld.stackoverflow.model.Votable;

public interface ReputationStrategy {
    void updateReputation(Votable target, VoteType voteType);
}
