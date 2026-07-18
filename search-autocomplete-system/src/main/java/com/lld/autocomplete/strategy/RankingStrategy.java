package com.lld.autocomplete.strategy;

import com.lld.autocomplete.model.TrieNode;
import java.util.List;

public interface RankingStrategy {
    List<String> rank(TrieNode rootNode, String prefix, int maxResults);
}
