package com.lld.searchengine.service;

import com.lld.searchengine.model.Document;
import com.lld.searchengine.repository.InvertedIndex;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Service
public class IndexingService {

    private final InvertedIndex invertedIndex;

    public IndexingService(InvertedIndex invertedIndex) {
        this.invertedIndex = invertedIndex;
    }

    public void indexDocument(Document document) {
        String text = (document.getTitle() + " " + document.getContent()).toLowerCase();
        
        // Simple tokenization by splitting on non-alphanumeric characters
        String[] tokens = text.split("\\W+");
        
        Map<String, Integer> termFrequencies = new HashMap<>();
        for (String token : tokens) {
            if (!token.isEmpty()) {
                termFrequencies.put(token, termFrequencies.getOrDefault(token, 0) + 1);
            }
        }
        
        invertedIndex.addDocument(document, termFrequencies);
    }
}
