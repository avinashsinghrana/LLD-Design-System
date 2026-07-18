package com.lld.searchengine.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchResult implements Comparable<SearchResult> {
    private Document document;
    private double score;

    @Override
    public int compareTo(SearchResult other) {
        // Higher score first
        return Double.compare(other.score, this.score);
    }
}
