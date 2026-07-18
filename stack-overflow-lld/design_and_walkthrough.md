# Stack Overflow LLD

## Overview
This project implements the core domain logic for a Stack Overflow-like platform. It allows users to ask questions, post answers, add comments, and cast votes. The system calculates and tracks user reputation changes based on interactions (upvotes/downvotes, accepting answers). 

## Architecture
The system is built as a Spring Boot application using Java, structured into multiple layers:
1. **Model Layer**: Represents the domain entities (`User`, `Question`, `Answer`, `Comment`, `Vote`, `Tag`). 
2. **Repository Layer**: Acts as in-memory storage for entities utilizing thread-safe data structures (`ConcurrentHashMap`).
3. **Service Layer**: Implements business logic and orchestrates models and repositories. Divided into:
   - `UserService`: Manages users.
   - `QuestionService`: Handles asking questions and tag-based searching.
   - `AnswerService`: Handles posting answers.
   - `InteractionService`: Manages comments and answer acceptance.
   - `VotingService`: Handles casting votes and triggering reputation strategies.
4. **Pattern Layer**: Contains specific Design Patterns applied for scalability and maintainability.

## Design Patterns Used

1. **Strategy Pattern**
   - **Why**: Different entities (Questions and Answers) yield different reputation points when upvoted or downvoted. For example, upvoting an answer gives +10 reputation, while upvoting a question gives +5. 
   - **Implementation**: `ReputationStrategy` interface with `QuestionReputationStrategy` and `AnswerReputationStrategy` classes. `VotingService` uses this interface to apply the appropriate reputation changes dynamically.

2. **Builder Pattern**
   - **Why**: The `Question` entity requires multiple attributes during creation, some optional and some required (title, content, author, tags). A constructor with many parameters becomes error-prone.
   - **Implementation**: The `Question` class includes a static `Builder` class to cleanly construct instances.

3. **Composite/Interface Segregation (Votable)**
   - **Why**: Questions and Answers both support voting, but they are separate entities. To avoid duplicating vote handling logic, an abstraction is needed.
   - **Implementation**: The `Votable` interface defines contract methods like `addVote()` and `getVoteCount()`. Both `Question` and `Answer` implement this, allowing the `VotingService` to handle any votable object uniformly.

## Code Walkthrough
1. **Creating a User**: Use `UserService.createUser(username, email)`. It generates a unique ID and persists the user.
2. **Asking a Question**: Use `QuestionService.askQuestion(author, title, content, tags)`. It uses the `Question.Builder` to assemble the object and stores it in `QuestionRepository`.
3. **Answering**: Use `AnswerService.answerQuestion(author, question, content)`. The answer is inherently linked to the question.
4. **Voting**: Call `VotingService.castVote(user, target, voteType, strategy)`. You pass the target (`Question` or `Answer`) and the corresponding `ReputationStrategy`. The vote is recorded in the target's list of votes, and the strategy applies reputation rules to the target's author.
5. **Accepting an Answer**: Use `InteractionService.acceptAnswer(user, question, answer)`. It validates that the requester is the question author, marks the answer as accepted, and awards the author a flat +15 reputation.
