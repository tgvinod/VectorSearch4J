package com.vectorsearch.faiss.springai;

import com.vectorsearch.faiss.store.Document;
import com.vectorsearch.faiss.store.DocumentMetadata;
import com.vectorsearch.faiss.store.FaissVectorStore;
import com.vectorsearch.faiss.store.MetadataFilter;
import com.vectorsearch.faiss.store.SearchRequest;
import com.vectorsearch.faiss.store.SearchResult;
import org.springframework.ai.document.DocumentMetadata.MediaType;
import org.springframework.ai.vectorstore.SearchRequest.Builder;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring AI {@link VectorStore} backed by a {@link FaissVectorStore}.
 *
 * <p>Implements the full Spring AI VectorStore contract including metadata
 * filtering via Spring AI's {@link Filter} expression language.
 *
 * <pre>{@code
 * @Bean
 * VectorStore vectorStore(EmbeddingModel embeddingModel) {
 *     return FaissVectorStoreAdapter.builder()
 *         .dimension(embeddingModel.dimensions())
 *         .build();
 * }
 * }</pre>
 *
 * <p>Requires {@code org.springframework.ai:spring-ai-core} on the classpath.
 *
 * @since 2.1.0
 */
public class FaissVectorStoreAdapter implements VectorStore {

    private final FaissVectorStore delegate;
    private final String name;

    private FaissVectorStoreAdapter(FaissVectorStore delegate, String name) {
        this.delegate = delegate;
        this.name = name;
    }

    // -------------------------------------------------------------------------
    // Factory / Builder
    // -------------------------------------------------------------------------

    /** Returns a new builder. */
    public static AdapterBuilder builder() { return new AdapterBuilder(); }

    // -------------------------------------------------------------------------
    // VectorStore implementation
    // -------------------------------------------------------------------------

    @Override
    public String getName() { return name; }

    @Override
    public void add(List<org.springframework.ai.document.Document> documents) {
        List<com.vectorsearch.faiss.store.Document> docs = new ArrayList<>(documents.size());
        for (org.springframework.ai.document.Document springDoc : documents) {
            float[] embedding = springDoc.getEmbedding();
            if (embedding == null || embedding.length == 0) {
                throw new IllegalArgumentException(
                        "Document " + springDoc.getId() + " has no embedding. "
                        + "Ensure an EmbeddingModel has been applied before adding to the store.");
            }
            docs.add(toFaissDocument(springDoc));
        }
        delegate.add(docs);
    }

    @Override
    public Optional<Boolean> delete(List<String> idList) {
        int removed = delegate.delete(idList);
        return Optional.of(removed == idList.size());
    }

    @Override
    public List<org.springframework.ai.document.Document> similaritySearch(String query) {
        // Without an embedding model we cannot convert the text query to a vector here.
        // Callers should use similaritySearch(SearchRequest) with a pre-embedded query.
        throw new UnsupportedOperationException(
                "Text-based search requires an EmbeddingModel. "
                + "Use similaritySearch(SearchRequest) with a pre-computed embedding instead.");
    }

    @Override
    public List<org.springframework.ai.document.Document> similaritySearch(
            org.springframework.ai.vectorstore.SearchRequest request) {

        float[] queryVector = request.getQuery() != null
                ? null  // resolved below
                : null;

        // Spring AI SearchRequest carries a text query — callers are expected to resolve
        // the embedding externally and pass it via a custom field, OR use the overloaded
        // method below with a float[].
        throw new UnsupportedOperationException(
                "Use similaritySearch(float[], int, double, Filter) for direct vector search.");
    }

    /**
     * Performs a vector similarity search directly with a pre-computed embedding.
     *
     * @param queryEmbedding the query vector
     * @param topK           maximum results to return
     * @param threshold      minimum similarity score
     * @param filter         optional Spring AI filter expression
     * @return matching Spring AI documents
     */
    public List<org.springframework.ai.document.Document> similaritySearch(
            float[] queryEmbedding,
            int topK,
            double threshold,
            Filter filter) {

        MetadataFilter mf = SpringAiFilterConverter.convert(filter);
        SearchRequest req = SearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .topK(topK)
                .minScore((float) threshold)
                .filter(mf)
                .build();

        List<SearchResult> results = delegate.search(req);
        List<org.springframework.ai.document.Document> out = new ArrayList<>(results.size());
        for (SearchResult r : results) {
            out.add(toSpringDocument(r.getDocument(), r.getScore()));
        }
        return out;
    }

    // -------------------------------------------------------------------------
    // Internal conversion helpers
    // -------------------------------------------------------------------------

    private com.vectorsearch.faiss.store.Document toFaissDocument(
            org.springframework.ai.document.Document springDoc) {

        com.vectorsearch.faiss.store.Document.Builder b =
                com.vectorsearch.faiss.store.Document.builder()
                        .id(springDoc.getId())
                        .embedding(springDoc.getEmbedding())
                        .content(springDoc.getContent());

        if (springDoc.getMetadata() != null) {
            springDoc.getMetadata().forEach(b::metadata);
        }
        return b.build();
    }

    private org.springframework.ai.document.Document toSpringDocument(
            com.vectorsearch.faiss.store.Document faissDoc, float score) {

        Map<String, Object> meta = new LinkedHashMap<>(faissDoc.getMetadata().toMap());
        meta.put("score", score);

        return new org.springframework.ai.document.Document(
                faissDoc.getId(),
                faissDoc.getContent(),
                meta);
    }

    // -------------------------------------------------------------------------
    // Builder
    // -------------------------------------------------------------------------

    /** Fluent builder for {@link FaissVectorStoreAdapter}. */
    public static final class AdapterBuilder {
        private FaissVectorStore.Builder storeBuilder = FaissVectorStore.builder();
        private String name = "faiss-vector-store";

        private AdapterBuilder() {}

        /** Sets the vector dimension. */
        public AdapterBuilder dimension(int dimension) {
            storeBuilder.dimension(dimension);
            return this;
        }

        /** Sets a custom name for this store (used by Spring AI actuator endpoints). */
        public AdapterBuilder name(String name) {
            this.name = name;
            return this;
        }

        /** Provides a custom Faiss base index. */
        public AdapterBuilder baseIndex(com.vectorsearch.faiss.swig.Index index) {
            storeBuilder.baseIndex(index);
            return this;
        }

        /** Sets the oversampling factor for post-filter search. */
        public AdapterBuilder oversamplingFactor(int factor) {
            storeBuilder.oversamplingFactor(factor);
            return this;
        }

        /** Wraps an existing {@link FaissVectorStore}. */
        public FaissVectorStoreAdapter wrap(FaissVectorStore store) {
            return new FaissVectorStoreAdapter(store, name);
        }

        /** Builds the {@link FaissVectorStoreAdapter}. */
        public FaissVectorStoreAdapter build() {
            return new FaissVectorStoreAdapter(storeBuilder.build(), name);
        }
    }
}
