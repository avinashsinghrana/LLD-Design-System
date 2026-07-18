package com.lld.autocomplete.service;

import com.lld.autocomplete.model.TrieNode;
import com.lld.autocomplete.repository.TrieRepository;
import com.lld.autocomplete.strategy.RankingStrategy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AutocompleteServiceImpl implements AutocompleteService {

    private final TrieRepository trieRepository;
    private final RankingStrategy rankingStrategy;
    private static final int MAX_SUGGESTIONS = 5;

    public AutocompleteServiceImpl(TrieRepository trieRepository, RankingStrategy rankingStrategy) {
        this.trieRepository = trieRepository;
        this.rankingStrategy = rankingStrategy;
    }

    @Override
    public void addSearchQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return;
        }
        trieRepository.insert(query.toLowerCase());
    }

    @Override
    public List<String> getSuggestions(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        prefix = prefix.toLowerCase();
        TrieNode node = trieRepository.searchNode(prefix);
        if (node == null) {
            return new ArrayList<>();
        }

        return rankingStrategy.rank(node, prefix, MAX_SUGGESTIONS);
    }
}

