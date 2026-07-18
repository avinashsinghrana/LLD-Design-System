package com.lld.searchengine.repository;

import com.lld.searchengine.model.Document;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InvertedIndex {
    // Map of word -> Document IDs
    private final Map<String, Set<String>> index = new ConcurrentHashMap<>();
    
    // Document Store: DocId -> Document
    private final Map<String, Document> documentStore = new ConcurrentHashMap<>();

    // Frequency Map: DocId -> (Word -> Frequency)
    private final Map<String, Map<String, Integer>> documentTermFrequency = new ConcurrentHashMap<>();

    public void addDocument(Document doc, Map<String, Integer> termFrequencies) {
        documentStore.put(doc.getId(), doc);
        documentTermFrequency.put(doc.getId(), termFrequencies);

        for (String term : termFrequencies.keySet()) {
            index.computeIfAbsent(term, k -> ConcurrentHashMap.newKeySet()).add(doc.getId());
        }
    }

    public Document getDocument(String docId) {
        return documentStore.get(docId);
    }

    public Set<String> getDocumentIdsForTerm(String term) {
        return index.getOrDefault(term, Collections.emptySet());
    }

    public int getTotalDocuments() {
        return documentStore.size();
    }

    public int getTermFrequencyInDocument(String docId, String term) {
        return documentTermFrequency.getOrDefault(docId, Collections.emptyMap()).getOrDefault(term, 0);
    }
    
    public int getDocumentFrequency(String term) {
        return getDocumentIdsForTerm(term).size();
    }

    public Collection<Document> getAllDocuments() {
        return documentStore.values();
    }
}
