package com.vectorsearch.faiss.store;

import java.util.Objects;

/**
 * Encapsulates all parameters for a vector similarity search.
 *
 * <pre>{@code
 * SearchRequest request = SearchRequest.builder()
 *     .queryEmbedding(queryVector)
 *     .topK(10)
 *     .minScore(0.7f)
 *     .filter(MetadataFilter.eq("source", "arxiv"))
 *     .build();
 * }</pre>
 *
 * @since 2.1.0
 */
public final class SearchRequest {

    private final float[] queryEmbedding;
    private final int topK;
    private final float minScore;
    private final MetadataFilter filter;

    private SearchRequest(Builder builder) {
        this.queryEmbedding = Objects.requireNonNull(builder.queryEmbedding, "queryEmbedding must not be null");
        this.topK = builder.topK;
        this.minScore = builder.minScore;
        this.filter = builder.filter != null ? builder.filter : MetadataFilter.matchAll();
    }

    /** Returns the query vector. */
    public float[] getQueryEmbedding() { return queryEmbedding; }

    /** Returns the maximum number of results to return. */
    public int getTopK() { return topK; }

    /**
     * Returns the minimum similarity score threshold (0.0 – 1.0 for cosine/IP,
     * or a maximum L2 distance depending on the index metric).
     * Defaults to {@code 0.0f} (no threshold).
     */
    public float getMinScore() { return minScore; }

    /** Returns the metadata filter predicate. Never null; defaults to {@link MetadataFilter#matchAll()}. */
    public MetadataFilter getFilter() { return filter; }

    /** Returns a new builder. */
    public static Builder builder() { return new Builder(); }

    /** Convenience factory for a simple unfiltered top-K request. */
    public static SearchRequest of(float[] queryEmbedding, int topK) {
        return builder().queryEmbedding(queryEmbedding).topK(topK).build();
    }

    @Override
    public String toString() {
        return "SearchRequest{topK=" + topK + ", minScore=" + minScore + "}";
    }

    /** Fluent builder for {@link SearchRequest}. */
    public static final class Builder {
        private float[] queryEmbedding;
        private int topK = 10;
        private float minScore = 0.0f;
        private MetadataFilter filter;

        private Builder() {}

        /** Sets the query embedding vector (required). */
        public Builder queryEmbedding(float[] queryEmbedding) {
            this.queryEmbedding = queryEmbedding;
            return this;
        }

        /** Sets the maximum number of results. Defaults to 10. */
        public Builder topK(int topK) {
            if (topK <= 0) throw new IllegalArgumentException("topK must be > 0, got: " + topK);
            this.topK = topK;
            return this;
        }

        /** Sets the minimum similarity score. Defaults to 0.0 (no threshold). */
        public Builder minScore(float minScore) {
            this.minScore = minScore;
            return this;
        }

        /** Sets the metadata filter. Defaults to match-all. */
        public Builder filter(MetadataFilter filter) {
            this.filter = filter;
            return this;
        }

        /** Builds the {@link SearchRequest}. */
        public SearchRequest build() { return new SearchRequest(this); }
    }
}
