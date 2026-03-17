package com.vectorsearch.faiss.store;

import java.util.Collection;
import java.util.List;

/**
 * Core interface for a document-level vector store backed by a Faiss index.
 *
 * <p>Implementations must be thread-safe for concurrent {@link #search} calls.
 * Mutating operations ({@link #add}, {@link #delete}) may serialize internally.
 *
 * @since 2.1.0
 */
public interface VectorStore {

    /**
     * Adds a single document to the store.
     *
     * @param document the document to add (embedding must match store dimension)
     * @throws IllegalArgumentException if the embedding dimension does not match
     */
    void add(Document document);

    /**
     * Adds multiple documents in a single batch.
     *
     * @param documents the documents to add
     * @throws IllegalArgumentException if any embedding dimension does not match
     */
    void add(List<Document> documents);

    /**
     * Searches for the most similar documents to the given query.
     *
     * @param request the search parameters including query vector, topK, min-score, and filter
     * @return ordered list of results (highest score first), never null, may be empty
     */
    List<SearchResult> search(SearchRequest request);

    /**
     * Convenience overload — unfiltered top-K search.
     *
     * @param queryEmbedding the query vector
     * @param topK           the maximum number of results
     * @return ordered list of results
     */
    default List<SearchResult> search(float[] queryEmbedding, int topK) {
        return search(SearchRequest.of(queryEmbedding, topK));
    }

    /**
     * Removes the document with the given ID from the store.
     *
     * @param id the document ID to remove
     * @return true if the document was found and removed
     */
    boolean delete(String id);

    /**
     * Removes all documents with the given IDs.
     *
     * @param ids document IDs to remove
     * @return number of documents actually removed
     */
    int delete(Collection<String> ids);

    /**
     * Returns the number of documents currently in the store.
     *
     * @return document count
     */
    long size();

    /**
     * Returns the vector dimension this store was configured with.
     *
     * @return embedding dimension
     */
    int getDimension();
}
