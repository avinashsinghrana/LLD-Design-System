package com.lld.autocomplete.controller;

import com.lld.autocomplete.service.AutocompleteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/autocomplete")
public class AutocompleteController {

    private final AutocompleteService autocompleteService;

    public AutocompleteController(AutocompleteService autocompleteService) {
        this.autocompleteService = autocompleteService;
    }

    @PostMapping("/add")
    public ResponseEntity<Void> addQuery(@RequestBody QueryRequest request) {
        autocompleteService.addSearchQuery(request.getQuery());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/suggest")
    public ResponseEntity<List<String>> getSuggestions(@RequestParam("prefix") String prefix) {
        List<String> suggestions = autocompleteService.getSuggestions(prefix);
        return ResponseEntity.ok(suggestions);
    }

    public static class QueryRequest {
        private String query;

        public String getQuery() {
            return query;
        }

        public void setQuery(String query) {
            this.query = query;
        }
    }
}
