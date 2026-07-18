package com.lld.stackoverflow.repository;

import com.lld.stackoverflow.model.Question;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class QuestionRepository {
    private final Map<String, Question> questions = new ConcurrentHashMap<>();

    public void save(Question question) {
        questions.put(question.getId(), question);
    }

    public Optional<Question> findById(String id) {
        return Optional.ofNullable(questions.get(id));
    }

    public List<Question> findAll() {
        return new ArrayList<>(questions.values());
    }

    public List<Question> findByTag(String tagName) {
        return questions.values().stream()
                .filter(q -> q.getTags().stream().anyMatch(t -> t.getName().equalsIgnoreCase(tagName)))
                .collect(Collectors.toList());
    }
}
