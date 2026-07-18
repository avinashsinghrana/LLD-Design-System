package com.lld.stackoverflow.service;

import com.lld.stackoverflow.model.Question;
import com.lld.stackoverflow.model.Tag;
import com.lld.stackoverflow.model.User;
import com.lld.stackoverflow.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuestionService {
    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public Question askQuestion(User author, String title, String content, List<String> tagNames) {
        List<Tag> tags = tagNames.stream().map(Tag::new).collect(Collectors.toList());
        Question question = new Question.Builder()
                .author(author)
                .title(title)
                .content(content)
                .tags(tags)
                .build();
        questionRepository.save(question);
        return question;
    }

    public Question getQuestion(String id) {
        return questionRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Question not found"));
    }

    public List<Question> searchByTag(String tagName) {
        return questionRepository.findByTag(tagName);
    }
}
