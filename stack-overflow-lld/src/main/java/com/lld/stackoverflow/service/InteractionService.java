package com.lld.stackoverflow.service;

import com.lld.stackoverflow.model.Answer;
import com.lld.stackoverflow.model.Comment;
import com.lld.stackoverflow.model.Question;
import com.lld.stackoverflow.model.User;
import org.springframework.stereotype.Service;

@Service
public class InteractionService {

    public Comment addCommentToQuestion(User user, Question question, String content) {
        Comment comment = new Comment(content, user);
        question.addComment(comment);
        return comment;
    }

    public Comment addCommentToAnswer(User user, Answer answer, String content) {
        Comment comment = new Comment(content, user);
        answer.addComment(comment);
        return comment;
    }

    public void acceptAnswer(User user, Question question, Answer answer) {
        if (!question.getAuthor().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Only the question author can accept an answer");
        }
        if (!question.getAnswers().contains(answer)) {
            throw new IllegalArgumentException("Answer does not belong to this question");
        }
        answer.accept();
        // Give reputation to answer author
        answer.getAuthor().updateReputation(15);
    }
}
