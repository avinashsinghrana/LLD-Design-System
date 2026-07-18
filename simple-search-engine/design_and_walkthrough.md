# Simple Search Engine LLD

## Architecture Overview
This project is a Spring Boot application designed to simulate a Simple Search Engine using in-memory data structures. It uses the classic Information Retrieval technique known as the **Inverted Index**.

### Components
1. **Document & SearchResult (Models)**: Represents the basic entity being indexed and returned. `SearchResult` implements `Comparable` to sort based on the score.
2. **InvertedIndex (Repository)**: Centralized, concurrent in-memory store. Maintains the mapping of words to document IDs. It also stores term frequencies per document and overall document frequency for scoring purposes.
3. **IndexingService**: Tokenizes incoming documents, calculates term frequencies, and stores the results in the `InvertedIndex`.
4. **SearchService**: Processes user queries, fetches matching documents from the `InvertedIndex`, and applies a ranking strategy.
5. **RankingStrategy**: Defines the contract for scoring matched documents. By default, a **TF-IDF** (Term Frequency - Inverse Document Frequency) strategy is implemented.

## Design Patterns Used

1. **Strategy Pattern (`RankingStrategy`)**:
   - **Why**: Search engines might use different algorithms for ranking (e.g., TF-IDF, BM25, PageRank, simple frequency). By defining a `RankingStrategy` interface, we can swap out algorithms easily or inject a different one depending on the environment or feature flags.
   - **Where**: `SearchService` holds a reference to `RankingStrategy`. The actual implementation (`TfIdfRankingStrategy`) is injected by Spring.

2. **Repository Pattern (`InvertedIndex`)**:
   - **Why**: Abstracts the data access layer. Even though we are using in-memory structures (`ConcurrentHashMap`), treating it as a repository means we can easily swap it for a real database (like Elasticsearch, Postgres, or Redis) later without changing the core business logic in services.

3. **Inversion of Control (IoC) / Dependency Injection**:
   - **Why**: Provided by Spring Boot. It loosely couples the components (e.g., injecting `InvertedIndex` into `IndexingService` and `TfIdfRankingStrategy`, and injecting those into `SearchService`).

## Data Structures

- `Map<String, Set<String>> index`: The core Inverted Index. Maps a word (term) to a `Set` of Document IDs containing that word. We use `ConcurrentHashMap` and thread-safe sets for concurrent safety.
- `Map<String, Document> documentStore`: Acts as a NoSQL key-value store mapping Document ID to the Document object.
- `Map<String, Map<String, Integer>> documentTermFrequency`: Caches the term frequencies (TF) for each document, saving computation during query time for the TF-IDF formula.

## Code Walkthrough

1. **Indexing**:
   When a user POSTs a document to `/api/search/index`, the `SearchController` calls `IndexingService`. The service concatenates title and content, splits it by non-alphanumeric characters, and loops through the tokens. It calculates the frequency of each token in this specific document. Finally, it stores the document and updates the `InvertedIndex`.

2. **Searching**:
   When a user sends a GET request to `/api/search?query=...`, `SearchService` is invoked. It tokenizes the query. For each term, it asks the `InvertedIndex` for the `Set` of Document IDs. It aggregates all unique matched Document IDs.

3. **Ranking**:
   For each matched document, `SearchService` asks `RankingStrategy` to calculate a score based on the query terms. The `TfIdfRankingStrategy` calculates the score by getting the TF (Term Frequency) from the index, and computing the IDF using the total document count and the DF (Document Frequency).
   After scoring, the documents are wrapped in `SearchResult` objects, sorted by score in descending order, and returned as a JSON response.
