package com.lld.searchengine.strategy;

import com.lld.searchengine.model.Document;
import com.lld.searchengine.repository.InvertedIndex;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TfIdfRankingStrategy implements RankingStrategy {

    private final InvertedIndex index;

    public TfIdfRankingStrategy(InvertedIndex index) {
        this.index = index;
    }

    @Override
    public double calculateScore(Document document, List<String> queryTerms) {
        double score = 0.0;
        int totalDocs = index.getTotalDocuments();

        for (String term : queryTerms) {
            int tf = index.getTermFrequencyInDocument(document.getId(), term);
            if (tf > 0) {
                int df = index.getDocumentFrequency(term);
                double idf = Math.log((double) totalDocs / (1 + df));
                score += (tf * idf);
            }
        }
        return score;
    }
}
