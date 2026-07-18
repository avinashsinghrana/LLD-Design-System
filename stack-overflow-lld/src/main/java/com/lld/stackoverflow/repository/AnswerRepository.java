package com.lld.stackoverflow.repository;

import com.lld.stackoverflow.model.Answer;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class AnswerRepository {
    private final Map<String, Answer> answers = new ConcurrentHashMap<>();

    public void save(Answer answer) {
        answers.put(answer.getId(), answer);
    }

    public Optional<Answer> findById(String id) {
        return Optional.ofNullable(answers.get(id));
    }
}
