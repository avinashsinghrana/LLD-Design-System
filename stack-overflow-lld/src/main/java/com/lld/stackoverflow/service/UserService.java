package com.lld.stackoverflow.service;

import com.lld.stackoverflow.model.User;
import com.lld.stackoverflow.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(String username, String email) {
        User user = new User(username, email);
        userRepository.save(user);
        return user;
    }

    public User getUser(String id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
