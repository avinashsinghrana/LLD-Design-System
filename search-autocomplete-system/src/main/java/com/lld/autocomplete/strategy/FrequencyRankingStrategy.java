package com.lld.autocomplete.strategy;

import com.lld.autocomplete.model.TrieNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

@Component
public class FrequencyRankingStrategy implements RankingStrategy {

    @Override
    public List<String> rank(TrieNode rootNode, String prefix, int maxResults) {
        PriorityQueue<SearchResult> pq = new PriorityQueue<>(
            Comparator.comparingInt(SearchResult::getFrequency).reversed()
        );
        
        dfs(rootNode, prefix, pq);

        List<String> result = new ArrayList<>();
        while (!pq.isEmpty() && result.size() < maxResults) {
            result.add(pq.poll().getQuery());
        }
        return result;
    }

    private void dfs(TrieNode node, String currentQuery, PriorityQueue<SearchResult> pq) {
        if (node.isEndOfWord()) {
            pq.offer(new SearchResult(currentQuery, node.getFrequency()));
        }
        for (java.util.Map.Entry<Character, TrieNode> entry : node.getChildren().entrySet()) {
            dfs(entry.getValue(), currentQuery + entry.getKey(), pq);
        }
    }

    private static class SearchResult {
        private String query;
        private int frequency;

        public SearchResult(String query, int frequency) {
            this.query = query;
            this.frequency = frequency;
        }

        public String getQuery() {
            return query;
        }

        public int getFrequency() {
            return frequency;
        }
    }
}
