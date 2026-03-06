package com.vectorsearch.faiss.store;

import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;

/**
 * Predicate interface for filtering documents by their {@link DocumentMetadata}.
 *
 * <p>Use the static factory methods to build filter expressions:
 * <pre>{@code
 * MetadataFilter filter = MetadataFilter.and(
 *     MetadataFilter.eq("source", "arxiv"),
 *     MetadataFilter.gte("year", 2023),
 *     MetadataFilter.in("tags", List.of("ai", "nlp"))
 * );
 *
 * boolean match = filter.matches(document.getMetadata());
 * }</pre>
 *
 * @since 2.1.0
 */
@FunctionalInterface
public interface MetadataFilter {

    /**
     * Returns true if the given metadata satisfies this filter.
     *
     * @param metadata the document metadata to test
     * @return true if the document should be included
     */
    boolean matches(DocumentMetadata metadata);

    // -------------------------------------------------------------------------
    // Comparison filters
    // -------------------------------------------------------------------------

    /** Matches documents where {@code metadata[key] == value}. */
    static MetadataFilter eq(String key, Object value) {
        return meta -> Objects.equals(meta.get(key), value);
    }

    /** Matches documents where {@code metadata[key] != value}. */
    static MetadataFilter ne(String key, Object value) {
        return meta -> !Objects.equals(meta.get(key), value);
    }

    /** Matches documents where {@code metadata[key] > value} (numeric comparison). */
    @SuppressWarnings("unchecked")
    static MetadataFilter gt(String key, Comparable<?> value) {
        return meta -> {
            Object v = meta.get(key);
            if (v == null) return false;
            try { return ((Comparable<Object>) v).compareTo(value) > 0; }
            catch (ClassCastException e) { return false; }
        };
    }

    /** Matches documents where {@code metadata[key] >= value} (numeric comparison). */
    @SuppressWarnings("unchecked")
    static MetadataFilter gte(String key, Comparable<?> value) {
        return meta -> {
            Object v = meta.get(key);
            if (v == null) return false;
            try { return ((Comparable<Object>) v).compareTo(value) >= 0; }
            catch (ClassCastException e) { return false; }
        };
    }

    /** Matches documents where {@code metadata[key] < value} (numeric comparison). */
    @SuppressWarnings("unchecked")
    static MetadataFilter lt(String key, Comparable<?> value) {
        return meta -> {
            Object v = meta.get(key);
            if (v == null) return false;
            try { return ((Comparable<Object>) v).compareTo(value) < 0; }
            catch (ClassCastException e) { return false; }
        };
    }

    /** Matches documents where {@code metadata[key] <= value} (numeric comparison). */
    @SuppressWarnings("unchecked")
    static MetadataFilter lte(String key, Comparable<?> value) {
        return meta -> {
            Object v = meta.get(key);
            if (v == null) return false;
            try { return ((Comparable<Object>) v).compareTo(value) <= 0; }
            catch (ClassCastException e) { return false; }
        };
    }

    /** Matches documents where {@code metadata[key]} is contained in the given collection. */
    static MetadataFilter in(String key, Collection<?> values) {
        Objects.requireNonNull(values, "values must not be null");
        return meta -> values.contains(meta.get(key));
    }

    /** Matches documents where {@code metadata[key]} is NOT contained in the given collection. */
    static MetadataFilter notIn(String key, Collection<?> values) {
        Objects.requireNonNull(values, "values must not be null");
        return meta -> !values.contains(meta.get(key));
    }

    /** Matches documents where the given key is absent or its value is null. */
    static MetadataFilter isNull(String key) {
        return meta -> meta.get(key) == null;
    }

    /** Matches documents where the given key is present with a non-null value. */
    static MetadataFilter isNotNull(String key) {
        return meta -> meta.get(key) != null;
    }

    // -------------------------------------------------------------------------
    // Logical combinators
    // -------------------------------------------------------------------------

    /** Matches only if ALL of the given filters match. */
    static MetadataFilter and(MetadataFilter... filters) {
        Objects.requireNonNull(filters, "filters must not be null");
        return meta -> {
            for (MetadataFilter f : filters) {
                if (!f.matches(meta)) return false;
            }
            return true;
        };
    }

    /** Matches if ANY of the given filters match. */
    static MetadataFilter or(MetadataFilter... filters) {
        Objects.requireNonNull(filters, "filters must not be null");
        return meta -> {
            for (MetadataFilter f : filters) {
                if (f.matches(meta)) return true;
            }
            return false;
        };
    }

    /** Negates the given filter. */
    static MetadataFilter not(MetadataFilter filter) {
        Objects.requireNonNull(filter, "filter must not be null");
        return meta -> !filter.matches(meta);
    }

    /** A filter that always returns true (no filtering). */
    static MetadataFilter matchAll() {
        return meta -> true;
    }
}
