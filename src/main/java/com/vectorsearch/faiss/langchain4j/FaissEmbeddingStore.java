package com.vectorsearch.faiss.langchain4j;

import com.vectorsearch.faiss.store.Document;
import com.vectorsearch.faiss.store.DocumentMetadata;
import com.vectorsearch.faiss.store.FaissVectorStore;
import com.vectorsearch.faiss.store.MetadataFilter;
import com.vectorsearch.faiss.store.SearchRequest;
import com.vectorsearch.faiss.store.SearchResult;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * LangChain4j {@link EmbeddingStore}{@code <TextSegment>} backed by a
 * {@link FaissVectorStore}.
 *
 * <p>Drop-in replacement for any LangChain4j-compatible embedding store.
 * Metadata attached to {@link TextSegment} instances is preserved and can be
 * queried using LangChain4j {@link dev.langchain4j.store.embedding.filter.Filter} expressions.
 *
 * <pre>{@code
 * EmbeddingStore<TextSegment> store = FaissEmbeddingStore.builder()
 *     .dimension(384)
 *     .build();
 *
 * // Use with any LangChain4j EmbeddingStoreIngestor or retriever
 * }</pre>
 *
 * <p>Requires {@code dev.langchain4j:langchain4j-core} on the classpath.
 *
 * @since 2.1.0
 */
public class FaissEmbeddingStore implements EmbeddingStore<TextSegment> {

    private static final String CONTENT_KEY = "__content__";

    private final FaissVectorStore delegate;

    private FaissEmbeddingStore(FaissVectorStore delegate) {
        this.delegate = delegate;
    }

    // -------------------------------------------------------------------------
    // Factory / Builder
    // -------------------------------------------------------------------------

    /** Returns a new builder. */
    public static Builder builder() { return new Builder(); }

    /**
     * Convenience factory for a flat L2 index with the given dimension.
     *
     * @param dimension embedding dimension
     * @return ready-to-use store
     */
    public static FaissEmbeddingStore withDimension(int dimension) {
        return builder().dimension(dimension).build();
    }

    // -------------------------------------------------------------------------
    // EmbeddingStore implementation
    // -------------------------------------------------------------------------

    @Override
    public String add(Embedding embedding) {
        String id = UUID.randomUUID().toString();
        add(id, embedding);
        return id;
    }

    @Override
    public void add(String id, Embedding embedding) {
        Document doc = Document.builder()
                .id(id)
                .embedding(embedding.vector())
                .build();
        delegate.add(doc);
    }

    @Override
    public String add(Embedding embedding, TextSegment textSegment) {
        String id = UUID.randomUUID().toString();
        delegate.add(toDocument(id, embedding, textSegment));
        return id;
    }

    @Override
    public List<String> addAll(List<Embedding> embeddings) {
        List<String> ids = new ArrayList<>(embeddings.size());
        List<Document> docs = new ArrayList<>(embeddings.size());
        for (Embedding emb : embeddings) {
            String id = UUID.randomUUID().toString();
            ids.add(id);
            docs.add(Document.builder().id(id).embedding(emb.vector()).build());
        }
        delegate.add(docs);
        return ids;
    }

    @Override
    public List<String> addAll(List<Embedding> embeddings, List<TextSegment> segments) {
        List<String> ids = new ArrayList<>(embeddings.size());
        List<Document> docs = new ArrayList<>(embeddings.size());
        for (int i = 0; i < embeddings.size(); i++) {
            String id = UUID.randomUUID().toString();
            ids.add(id);
            docs.add(toDocument(id, embeddings.get(i), segments.get(i)));
        }
        delegate.add(docs);
        return ids;
    }

    @Override
    public void remove(String id) {
        delegate.delete(id);
    }

    @Override
    public void removeAll(Collection<String> ids) {
        delegate.delete(ids);
    }

    @Override
    public void removeAll(dev.langchain4j.store.embedding.filter.Filter filter) {
        MetadataFilter mf = LangChain4jFilterConverter.convert(filter);
        // Collect all IDs matching the filter, then delete them
        List<String> toDelete = new ArrayList<>();
        // We search with a large k to collect candidates; simpler than exposing an iterator
        // In practice callers should avoid removeAll on large stores without precise filters.
        delegate.search(SearchRequest.builder()
                .queryEmbedding(new float[delegate.getDimension()])
                .topK((int) Math.min(delegate.size(), Integer.MAX_VALUE))
                .filter(mf)
                .build())
                .forEach(r -> toDelete.add(r.getDocument().getId()));
        delegate.delete(toDelete);
    }

    @Override
    public void removeAll() {
        // Rebuild a fresh store — simplest correct implementation
        long total = delegate.size();
        if (total == 0) return;
        List<SearchResult> all = delegate.search(SearchRequest.builder()
                .queryEmbedding(new float[delegate.getDimension()])
                .topK((int) Math.min(total, Integer.MAX_VALUE))
                .build());
        List<String> ids = new ArrayList<>();
        all.forEach(r -> ids.add(r.getDocument().getId()));
        delegate.delete(ids);
    }

    @Override
    public EmbeddingSearchResult<TextSegment> search(EmbeddingSearchRequest request) {
        MetadataFilter filter = LangChain4jFilterConverter.convert(request.filter());
        SearchRequest sr = SearchRequest.builder()
                .queryEmbedding(request.queryEmbedding().vector())
                .topK(request.maxResults())
                .minScore((float) request.minScore())
                .filter(filter)
                .build();

        List<SearchResult> results = delegate.search(sr);
        List<EmbeddingMatch<TextSegment>> matches = new ArrayList<>(results.size());
        for (SearchResult r : results) {
            TextSegment segment = toTextSegment(r.getDocument());
            Embedding embedding = Embedding.from(r.getDocument().getEmbedding());
            matches.add(new EmbeddingMatch<>(
                    (double) r.getScore(),
                    r.getDocument().getId(),
                    embedding,
                    segment));
        }
        return new EmbeddingSearchResult<>(matches);
    }

    // -------------------------------------------------------------------------
    // Internal conversion helpers
    // -------------------------------------------------------------------------

    private Document toDocument(String id, Embedding embedding, TextSegment segment) {
        Document.Builder builder = Document.builder()
                .id(id)
                .embedding(embedding.vector())
                .content(segment.text())
                .metadata(CONTENT_KEY, segment.text());

        if (segment.metadata() != null) {
            segment.metadata().toMap().forEach(builder::metadata);
        }
        return builder.build();
    }

    private TextSegment toTextSegment(Document doc) {
        String content = doc.getContent();
        if (content == null) return null;

        Map<String, Object> rawMeta = new LinkedHashMap<>(doc.getMetadata().toMap());
        rawMeta.remove(CONTENT_KEY);

        Map<String, String> stringMeta = new LinkedHashMap<>();
        rawMeta.forEach((k, v) -> stringMeta.put(k, v != null ? v.toString() : null));

        return TextSegment.from(content, Metadata.from(stringMeta));
    }

    // -------------------------------------------------------------------------
    // Builder
    // -------------------------------------------------------------------------

    /** Fluent builder for {@link FaissEmbeddingStore}. */
    public static final class Builder {
        private FaissVectorStore.Builder storeBuilder = FaissVectorStore.builder();

        private Builder() {}

        /** Sets the vector dimension. */
        public Builder dimension(int dimension) {
            storeBuilder.dimension(dimension);
            return this;
        }

        /** Provides a custom Faiss base index. */
        public Builder baseIndex(com.vectorsearch.faiss.swig.Index index) {
            storeBuilder.baseIndex(index);
            return this;
        }

        /** Sets the oversampling factor for post-filter search. */
        public Builder oversamplingFactor(int factor) {
            storeBuilder.oversamplingFactor(factor);
            return this;
        }

        /** Wraps an existing {@link FaissVectorStore}. */
        public FaissEmbeddingStore wrap(FaissVectorStore store) {
            return new FaissEmbeddingStore(store);
        }

        /** Builds the {@link FaissEmbeddingStore}. */
        public FaissEmbeddingStore build() {
            return new FaissEmbeddingStore(storeBuilder.build());
        }
    }
}
