package com.vectorsearch.faiss.store;

import java.util.Objects;

/**
 * A single result returned from a {@link VectorStore#search} operation.
 *
 * <p>Contains the matched {@link Document} and its similarity score. Higher scores
 * indicate greater similarity (inner-product / cosine). For L2 indices the raw
 * distance is negated so that ranking remains highest-first.
 *
 * @since 2.1.0
 */
public final class SearchResult {

    private final Document document;
    private final float score;

    private SearchResult(Document document, float score) {
        this.document = Objects.requireNonNull(document, "document must not be null");
        this.score = score;
    }

    /**
     * Creates a new {@link SearchResult}.
     *
     * @param document the matched document
     * @param score    the similarity score
     * @return result instance
     */
    public static SearchResult of(Document document, float score) {
        return new SearchResult(document, score);
    }

    /** Returns the matched document. */
    public Document getDocument() { return document; }

    /**
     * Returns the similarity score. For inner-product and cosine indices this is
     * the raw dot product / cosine. For L2 indices this is the negated distance
     * ({@code -distance}), so results are always ranked highest-first.
     */
    public float getScore() { return score; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SearchResult)) return false;
        SearchResult that = (SearchResult) o;
        return Float.compare(that.score, score) == 0 && Objects.equals(document, that.document);
    }

    @Override
    public int hashCode() { return Objects.hash(document, score); }

    @Override
    public String toString() {
        return "SearchResult{score=" + score + ", document=" + document + "}";
    }
}
