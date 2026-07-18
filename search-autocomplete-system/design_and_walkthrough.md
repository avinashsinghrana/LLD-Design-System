# Search Autocomplete System - Low Level Design

This project is a Spring Boot application demonstrating a Low-Level Design (LLD) for a Search Autocomplete System (like Google Search Autocomplete). It efficiently stores and retrieves search queries based on their frequency using a Trie data structure.

## Architecture

The system uses a classic layered architecture pattern:

1.  **Controller Layer (`AutocompleteController`)**: Exposes RESTful endpoints for adding search queries and fetching autocomplete suggestions.
2.  **Service Layer (`AutocompleteService`, `AutocompleteServiceImpl`)**: Contains the business logic. It orchestrates the retrieval of the appropriate Trie node and then uses a ranking strategy to return the top suggestions.
3.  **Repository Layer (`TrieRepository`)**: Encapsulates data storage using an in-memory Trie structure.
4.  **Domain Models (`TrieNode`)**: Represents the nodes within the Trie.
5.  **Strategy Layer (`RankingStrategy`)**: Used to determine how to rank the suggestions (e.g., by frequency).

## Design Patterns Used

1.  **Composite Pattern (Trie Data Structure):**
    *   **Why**: The `TrieNode` inherently uses the Composite pattern. Each node is composed of a map of child nodes (which are also `TrieNode` objects). This is perfect for autocomplete because it allows searching prefixes character-by-character in $O(L)$ time where $L$ is the length of the prefix.
2.  **Strategy Pattern (`RankingStrategy`):**
    *   **Why**: An autocomplete system can rank suggestions in various ways: purely by frequency, by recency, or by a combination (using machine learning models in a real-world scenario). The `RankingStrategy` interface allows us to swap out the ranking algorithm without changing the `AutocompleteService`. We implemented a `FrequencyRankingStrategy` as the default.
3.  **Dependency Injection (IoC):**
    *   **Why**: Provided by Spring Framework to manage lifecycles and inject `TrieRepository` and `RankingStrategy` into the `AutocompleteServiceImpl`.
4.  **Singleton Pattern:**
    *   **Why**: The `TrieRepository` (managed as a Spring `@Repository`) ensures that there is only one instance of the Trie in memory across the entire application lifecycle.

## Code Walkthrough

1.  **Adding a Search Query:**
    *   When a user searches for something, the client calls `POST /api/v1/autocomplete/add`.
    *   The controller forwards this to `AutocompleteService.addSearchQuery()`.
    *   The `TrieRepository` traverses the string character by character. If a child node for a character doesn't exist, it creates one.
    *   At the end of the word, it sets `isEndOfWord = true` and increments the `frequency` of that node.

2.  **Getting Suggestions:**
    *   As the user types, the client calls `GET /api/v1/autocomplete/suggest?prefix=app`.
    *   The `TrieRepository.searchNode(prefix)` method walks down the Trie to find the node representing the end of the prefix. If the prefix is "app", it returns the node corresponding to the second 'p'.
    *   If no such node exists, an empty list is returned.
    *   If the node exists, `AutocompleteService` delegates to the `FrequencyRankingStrategy`.
    *   The strategy performs a Depth-First Search (DFS) starting from that prefix node to find all complete words in that subtree.
    *   It uses a `PriorityQueue` (Max-Heap based on frequency) to sort these results and returns the Top-K (default 5) suggestions back to the user.

## Future Optimizations (Beyond basic LLD)

*   **Top-K Caching at Node Level**: Instead of running DFS every time, we can cache the top K search terms *at each node* during insertion. This trades space for time, making search $O(L)$ instead of $O(L + N \log K)$.
*   **Persistent Storage**: Connect to a NoSQL database or a highly available cache (like Redis) to store the Trie for horizontal scaling.
