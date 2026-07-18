package com.lld.searchengine.service;

import com.lld.searchengine.model.Document;
import com.lld.searchengine.model.SearchResult;
import com.lld.searchengine.repository.InvertedIndex;
import com.lld.searchengine.strategy.RankingStrategy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SearchService {

    private final InvertedIndex invertedIndex;
    private final RankingStrategy rankingStrategy;

    public SearchService(InvertedIndex invertedIndex, RankingStrategy rankingStrategy) {
        this.invertedIndex = invertedIndex;
        this.rankingStrategy = rankingStrategy;
    }

    public List<SearchResult> search(String query) {
        List<String> queryTerms = tokenize(query);
        if (queryTerms.isEmpty()) {
            return Collections.emptyList();
        }

        // Find all documents containing at least one query term
        Set<String> matchedDocIds = new HashSet<>();
        for (String term : queryTerms) {
            matchedDocIds.addAll(invertedIndex.getDocumentIdsForTerm(term));
        }

        List<SearchResult> results = new ArrayList<>();
        for (String docId : matchedDocIds) {
            Document doc = invertedIndex.getDocument(docId);
            double score = rankingStrategy.calculateScore(doc, queryTerms);
            if (score > 0) {
                results.add(new SearchResult(doc, score));
            }
        }

        // Sort by score descending
        Collections.sort(results);
        
        return results;
    }
    
    private List<String> tokenize(String query) {
        return Arrays.stream(query.toLowerCase().split("\\W+"))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
