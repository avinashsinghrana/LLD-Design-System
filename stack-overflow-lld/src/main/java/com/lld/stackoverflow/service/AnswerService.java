package com.lld.stackoverflow.service;

import com.lld.stackoverflow.model.Answer;
import com.lld.stackoverflow.model.Question;
import com.lld.stackoverflow.model.User;
import com.lld.stackoverflow.repository.AnswerRepository;
import org.springframework.stereotype.Service;

@Service
public class AnswerService {
    private final AnswerRepository answerRepository;

    public AnswerService(AnswerRepository answerRepository) {
        this.answerRepository = answerRepository;
    }

    public Answer answerQuestion(User author, Question question, String content) {
        Answer answer = new Answer(content, author, question);
        question.addAnswer(answer);
        answerRepository.save(answer);
        return answer;
    }

    public Answer getAnswer(String id) {
        return answerRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Answer not found"));
    }
}
