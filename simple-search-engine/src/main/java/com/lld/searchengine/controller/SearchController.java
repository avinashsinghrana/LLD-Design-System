package com.lld.searchengine.controller;

import com.lld.searchengine.model.Document;
import com.lld.searchengine.model.SearchResult;
import com.lld.searchengine.service.IndexingService;
import com.lld.searchengine.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final IndexingService indexingService;
    private final SearchService searchService;

    public SearchController(IndexingService indexingService, SearchService searchService) {
        this.indexingService = indexingService;
        this.searchService = searchService;
    }

    @PostMapping("/index")
    public ResponseEntity<String> indexDocument(@RequestBody Document document) {
        indexingService.indexDocument(document);
        return ResponseEntity.ok("Document indexed successfully.");
    }

    @GetMapping
    public ResponseEntity<List<SearchResult>> search(@RequestParam String query) {
        List<SearchResult> results = searchService.search(query);
        return ResponseEntity.ok(results);
    }
}
