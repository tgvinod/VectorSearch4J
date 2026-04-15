package com.vectorsearch.faiss.store;

import com.vectorsearch.faiss.swig.IndexFlatIP;
import com.vectorsearch.faiss.swig.IndexFlatL2;
import com.vectorsearch.faiss.swig.IndexHNSWFlat;
import com.vectorsearch.faiss.swig.IndexIVFFlat;
import com.vectorsearch.faiss.swig.MetricType;

/**
 * Convenience factory for constructing {@link FaissVectorStore} instances
 * with common Faiss index configurations.
 *
 * <pre>{@code
 * // Flat L2 (exact search, small datasets)
 * FaissVectorStore store = VectorStoreBuilder.flatL2(384);
 *
 * // HNSW (fast approximate search, large datasets)
 * FaissVectorStore store = VectorStoreBuilder.hnsw(384, 32);
 *
 * // Full control via builder
 * FaissVectorStore store = VectorStoreBuilder.create()
 *     .dimension(384)
 *     .indexType(VectorStoreBuilder.IndexType.FLAT_IP)
 *     .oversamplingFactor(5)
 *     .build();
 * }</pre>
 *
 * @since 2.1.0
 */
public final class VectorStoreBuilder {

    /** Pre-defined index types available through the simplified builder API. */
    public enum IndexType {
        /** Exact L2 (Euclidean) search. Best for small datasets (&lt;100K vectors). */
        FLAT_L2,
        /** Exact inner-product search. Use with normalised vectors for cosine similarity. */
        FLAT_IP,
        /** HNSW approximate search. Excellent recall/speed trade-off for large datasets. */
        HNSW
    }

    private VectorStoreBuilder() {}

    // -------------------------------------------------------------------------
    // Convenience factories
    // -------------------------------------------------------------------------

    /**
     * Creates a flat L2 store — exact Euclidean search.
     *
     * @param dimension vector dimension
     * @return ready-to-use {@link FaissVectorStore}
     */
    public static FaissVectorStore flatL2(int dimension) {
        return FaissVectorStore.builder()
                .baseIndex(new IndexFlatL2(dimension))
                .build();
    }

    /**
     * Creates a flat inner-product store — use with L2-normalised vectors for cosine similarity.
     *
     * @param dimension vector dimension
     * @return ready-to-use {@link FaissVectorStore}
     */
    public static FaissVectorStore flatIP(int dimension) {
        return FaissVectorStore.builder()
                .baseIndex(new IndexFlatIP(dimension))
                .build();
    }

    /**
     * Creates an HNSW-backed store with the given M parameter.
     * HNSW provides excellent recall/speed trade-off for large-scale ANN search.
     *
     * @param dimension vector dimension
     * @param m         number of neighbours per node (typical range: 8–64; higher = better recall, more RAM)
     * @return ready-to-use {@link FaissVectorStore}
     */
    public static FaissVectorStore hnsw(int dimension, int m) {
        return FaissVectorStore.builder()
                .baseIndex(new IndexHNSWFlat(dimension, m))
                .build();
    }

    // -------------------------------------------------------------------------
    // Full builder
    // -------------------------------------------------------------------------

    /** Returns a new fluent builder. */
    public static Builder create() { return new Builder(); }

    /** Fluent builder with index-type selector. */
    public static final class Builder {
        private int dimension = -1;
        private IndexType indexType = IndexType.FLAT_L2;
        private int hnswM = 32;
        private int oversamplingFactor = FaissVectorStore.DEFAULT_OVERSAMPLING_FACTOR;

        private Builder() {}

        /** Sets the vector dimension (required). */
        public Builder dimension(int dimension) {
            this.dimension = dimension;
            return this;
        }

        /** Selects the index type. Defaults to {@link IndexType#FLAT_L2}. */
        public Builder indexType(IndexType type) {
            this.indexType = type;
            return this;
        }

        /**
         * Sets the HNSW M parameter (only relevant when {@link IndexType#HNSW} is selected).
         * Defaults to 32.
         */
        public Builder hnswM(int m) {
            this.hnswM = m;
            return this;
        }

        /** Sets the oversampling factor for metadata post-filtering. Defaults to 3. */
        public Builder oversamplingFactor(int factor) {
            this.oversamplingFactor = factor;
            return this;
        }

        /** Builds the {@link FaissVectorStore}. */
        public FaissVectorStore build() {
            if (dimension <= 0) throw new IllegalStateException("dimension must be set");
            FaissVectorStore.Builder b = FaissVectorStore.builder()
                    .oversamplingFactor(oversamplingFactor);
            switch (indexType) {
                case FLAT_L2: b.baseIndex(new IndexFlatL2(dimension)); break;
                case FLAT_IP: b.baseIndex(new IndexFlatIP(dimension)); break;
                case HNSW:    b.baseIndex(new IndexHNSWFlat(dimension, hnswM)); break;
                default:      b.dimension(dimension);
            }
            return b.build();
        }
    }
}
