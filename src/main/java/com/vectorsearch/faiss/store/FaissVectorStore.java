package com.vectorsearch.faiss.store;

import com.vectorsearch.faiss.swig.Index;
import com.vectorsearch.faiss.swig.IndexFlatL2;
import com.vectorsearch.faiss.swig.IndexIDMap2;
import com.vectorsearch.faiss.swig.floatArray;
import com.vectorsearch.faiss.swig.longArray;
import com.vectorsearch.faiss.utils.JFaissInitializer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Faiss-backed implementation of {@link VectorStore} with metadata filtering support.
 *
 * <p>Internally wraps any Faiss {@link Index} in an {@link IndexIDMap2} to support
 * stable document IDs and deletion. Metadata is stored in a Java-side
 * {@link ConcurrentHashMap} keyed by sequential Faiss IDs.
 *
 * <h3>Filtering strategy</h3>
 * <p>Metadata filtering is performed as a <em>post-filter</em>: Faiss is queried for
 * {@code topK × oversamplingFactor} candidates, then the Java-side metadata predicate
 * is applied and the first {@code topK} matching results are returned.
 *
 * <pre>{@code
 * FaissVectorStore store = FaissVectorStore.builder()
 *     .dimension(384)
 *     .build();
 *
 * store.add(Document.builder()
 *     .embedding(vector)
 *     .content("Sample text")
 *     .metadata("source", "arxiv")
 *     .build());
 *
 * List<SearchResult> results = store.search(
 *     SearchRequest.builder()
 *         .queryEmbedding(query)
 *         .topK(5)
 *         .filter(MetadataFilter.eq("source", "arxiv"))
 *         .build());
 * }</pre>
 *
 * @since 2.1.0
 */
public class FaissVectorStore implements VectorStore, AutoCloseable {

    /** Default oversampling factor for post-filter searches. */
    public static final int DEFAULT_OVERSAMPLING_FACTOR = 3;

    private final IndexIDMap2 idMapIndex;
    private final int dimension;
    private final int oversamplingFactor;

    /** Maps Faiss long ID → Document (includes embedding + metadata). */
    private final ConcurrentHashMap<Long, Document> faissIdToDocument = new ConcurrentHashMap<>();

    /** Maps application String ID → Faiss long ID. */
    private final ConcurrentHashMap<String, Long> docIdToFaissId = new ConcurrentHashMap<>();

    /** Monotonically increasing ID generator. */
    private final AtomicLong nextFaissId = new AtomicLong(0L);

    /** Read lock allows concurrent searches; write lock serialises add/delete. */
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    private FaissVectorStore(Builder builder) {
        JFaissInitializer.initialize();
        this.dimension = builder.dimension;
        this.oversamplingFactor = builder.oversamplingFactor;
        Index baseIndex = builder.baseIndex != null
                ? builder.baseIndex
                : new IndexFlatL2(builder.dimension);
        this.idMapIndex = new IndexIDMap2(baseIndex);
    }

    // -------------------------------------------------------------------------
    // VectorStore implementation
    // -------------------------------------------------------------------------

    @Override
    public void add(Document document) {
        validateDimension(document);
        lock.writeLock().lock();
        try {
            long fid = nextFaissId.getAndIncrement();
            floatArray vec = toFloatArray(document.getEmbedding());
            longArray ids = new longArray(1);
            ids.setitem(0, fid);
            idMapIndex.add_with_ids(1, vec.cast(), ids.cast());
            faissIdToDocument.put(fid, document);
            docIdToFaissId.put(document.getId(), fid);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void add(List<Document> documents) {
        if (documents == null || documents.isEmpty()) return;
        documents.forEach(this::validateDimension);
        lock.writeLock().lock();
        try {
            int n = documents.size();
            floatArray vecs = new floatArray(n * dimension);
            longArray ids = new longArray(n);
            for (int i = 0; i < n; i++) {
                Document doc = documents.get(i);
                float[] emb = doc.getEmbedding();
                for (int j = 0; j < dimension; j++) {
                    vecs.setitem(i * dimension + j, emb[j]);
                }
                long fid = nextFaissId.getAndIncrement();
                ids.setitem(i, fid);
                faissIdToDocument.put(fid, doc);
                docIdToFaissId.put(doc.getId(), fid);
            }
            idMapIndex.add_with_ids(n, vecs.cast(), ids.cast());
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public List<SearchResult> search(SearchRequest request) {
        int oversampledK = request.getTopK() * oversamplingFactor;
        int totalDocs = (int) faissIdToDocument.mappingCount();
        int k = Math.min(oversampledK, Math.max(totalDocs, 1));

        floatArray queryVec = toFloatArray(request.getQueryEmbedding());
        floatArray distances = new floatArray(k);
        longArray indices = new longArray(k);

        lock.readLock().lock();
        try {
            idMapIndex.search(1, queryVec.cast(), k, distances.cast(), indices.cast());
        } finally {
            lock.readLock().unlock();
        }

        List<SearchResult> results = new ArrayList<>(request.getTopK());
        for (int i = 0; i < k && results.size() < request.getTopK(); i++) {
            long fid = indices.getitem(i);
            if (fid < 0) break; // Faiss returns -1 for unfilled slots

            Document doc = faissIdToDocument.get(fid);
            if (doc == null) continue;

            float rawScore = distances.getitem(i);
            // For L2 indices: negate so higher == better; for IP/cosine leave as-is
            float score = isL2Based() ? -rawScore : rawScore;

            if (score < request.getMinScore()) continue;
            if (!request.getFilter().matches(doc.getMetadata())) continue;

            results.add(SearchResult.of(doc, score));
        }
        return Collections.unmodifiableList(results);
    }

    @Override
    public boolean delete(String id) {
        lock.writeLock().lock();
        try {
            Long fid = docIdToFaissId.remove(id);
            if (fid == null) return false;
            faissIdToDocument.remove(fid);
            longArray idsToRemove = new longArray(1);
            idsToRemove.setitem(0, fid);
            com.vectorsearch.faiss.swig.IDSelectorBatch selector =
                    new com.vectorsearch.faiss.swig.IDSelectorBatch(1, idsToRemove.cast());
            idMapIndex.remove_ids(selector);
            return true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public int delete(Collection<String> ids) {
        int count = 0;
        for (String id : ids) {
            if (delete(id)) count++;
        }
        return count;
    }

    @Override
    public long size() { return faissIdToDocument.mappingCount(); }

    @Override
    public int getDimension() { return dimension; }

    // -------------------------------------------------------------------------
    // AutoCloseable
    // -------------------------------------------------------------------------

    @Override
    public void close() {
        lock.writeLock().lock();
        try {
            idMapIndex.delete();
        } finally {
            lock.writeLock().unlock();
        }
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private void validateDimension(Document doc) {
        if (doc.getEmbedding().length != dimension) {
            throw new IllegalArgumentException(
                    "Embedding dimension mismatch: expected " + dimension
                    + " but got " + doc.getEmbedding().length
                    + " for document id=" + doc.getId());
        }
    }

    private static floatArray toFloatArray(float[] src) {
        floatArray arr = new floatArray(src.length);
        for (int i = 0; i < src.length; i++) arr.setitem(i, src[i]);
        return arr;
    }

    private boolean isL2Based() {
        // IndexIDMap2 wraps the inner index; metric type L2 == 1
        return idMapIndex.getMetric_type().swigValue() == 1;
    }

    // -------------------------------------------------------------------------
    // Builder
    // -------------------------------------------------------------------------

    /** Returns a new builder. */
    public static Builder builder() { return new Builder(); }

    /**
     * Fluent builder for {@link FaissVectorStore}.
     */
    public static final class Builder {
        private int dimension = -1;
        private Index baseIndex;
        private int oversamplingFactor = DEFAULT_OVERSAMPLING_FACTOR;

        private Builder() {}

        /**
         * Sets the vector dimension (required when no custom base index is provided).
         *
         * @param dimension number of floats per vector
         */
        public Builder dimension(int dimension) {
            if (dimension <= 0) throw new IllegalArgumentException("dimension must be > 0");
            this.dimension = dimension;
            return this;
        }

        /**
         * Provides a custom Faiss index (e.g. {@code IndexHNSWFlat}, {@code IndexIVFFlat}).
         * If set, dimension is inferred from the index.
         *
         * @param index a trained or untrained Faiss index
         */
        public Builder baseIndex(Index index) {
            this.baseIndex = index;
            if (this.dimension <= 0) this.dimension = (int) index.getD();
            return this;
        }

        /**
         * Sets the oversampling factor for post-filter searches.
         * Faiss will retrieve {@code topK * factor} candidates before metadata filtering.
         * Defaults to {@value FaissVectorStore#DEFAULT_OVERSAMPLING_FACTOR}.
         *
         * @param factor oversampling multiplier (must be >= 1)
         */
        public Builder oversamplingFactor(int factor) {
            if (factor < 1) throw new IllegalArgumentException("oversamplingFactor must be >= 1");
            this.oversamplingFactor = factor;
            return this;
        }

        /**
         * Builds the {@link FaissVectorStore}.
         *
         * @throws IllegalStateException if dimension could not be determined
         */
        public FaissVectorStore build() {
            if (dimension <= 0 && baseIndex == null) {
                throw new IllegalStateException("Either dimension or baseIndex must be set");
            }
            return new FaissVectorStore(this);
        }
    }
}
