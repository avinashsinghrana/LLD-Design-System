package com.example.bloomfilter.controller;

import com.example.bloomfilter.service.UsernameService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usernames")
@RequiredArgsConstructor
public class UsernameController {

    private UsernameService usernameService;

    @PostMapping
    public ResponseEntity<String> register(@RequestParam String username) {
        boolean success = usernameService.registerUsername(username);
        if (success) {
            return ResponseEntity.ok("Username registered successfully");
        } else {
            return ResponseEntity.badRequest().body("Username already taken");
        }
    }

    @GetMapping("/check")
    public ResponseEntity<String> checkAvailability(@RequestParam String username) {
        boolean isAvailable = usernameService.isUsernameAvailable(username);
        if (isAvailable) {
            return ResponseEntity.ok("Username is available");
        } else {
            return ResponseEntity.ok("Username is NOT available");
        }
    }
}
