package com.lld.autocomplete.service;

import java.util.List;

public interface AutocompleteService {
    void addSearchQuery(String query);
    List<String> getSuggestions(String prefix);
}
