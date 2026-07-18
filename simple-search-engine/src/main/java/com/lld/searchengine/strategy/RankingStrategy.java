package com.lld.searchengine.strategy;

import com.lld.searchengine.model.Document;
import java.util.List;
import java.util.Set;

public interface RankingStrategy {
    double calculateScore(Document document, List<String> queryTerms);
}
