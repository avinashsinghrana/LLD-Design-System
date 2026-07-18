package com.lld.stackoverflow.service;

import com.lld.stackoverflow.model.User;
import com.lld.stackoverflow.model.Votable;
import com.lld.stackoverflow.model.Vote;
import com.lld.stackoverflow.model.VoteType;
import com.lld.stackoverflow.pattern.strategy.ReputationStrategy;
import org.springframework.stereotype.Service;

@Service
public class VotingService {

    public void castVote(User user, Votable target, VoteType voteType, ReputationStrategy strategy) {
        // Simple logic without check for existing votes by the same user to keep it simple,
        // though normally we'd check if user already voted and retract previous vote
        Vote vote = new Vote(user, voteType);
        target.addVote(vote);
        
        // Update reputation based on strategy
        strategy.updateReputation(target, voteType);
    }
}
