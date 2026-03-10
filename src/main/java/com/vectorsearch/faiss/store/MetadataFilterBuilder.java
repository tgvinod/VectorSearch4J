package com.vectorsearch.faiss.store;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Fluent builder for composing {@link MetadataFilter} expressions.
 *
 * <p>Supports chaining multiple conditions with AND semantics by default.
 * Use {@link #orMode()} to switch to OR semantics.
 *
 * <pre>{@code
 * MetadataFilter filter = MetadataFilterBuilder.newBuilder()
 *     .eq("source", "arxiv")
 *     .gte("year", 2022)
 *     .in("language", List.of("en", "fr"))
 *     .build();
 * }</pre>
 *
 * @since 2.1.0
 */
public final class MetadataFilterBuilder {

    private enum Mode { AND, OR }

    private final List<MetadataFilter> filters = new ArrayList<>();
    private Mode mode = Mode.AND;

    private MetadataFilterBuilder() {}

    /** Creates a new builder with default AND semantics. */
    public static MetadataFilterBuilder newBuilder() {
        return new MetadataFilterBuilder();
    }

    /** Switches combination mode to OR. All added conditions are OR-ed together. */
    public MetadataFilterBuilder orMode() {
        this.mode = Mode.OR;
        return this;
    }

    /** Switches combination mode to AND (default). */
    public MetadataFilterBuilder andMode() {
        this.mode = Mode.AND;
        return this;
    }

    /** Adds an equality condition. */
    public MetadataFilterBuilder eq(String key, Object value) {
        filters.add(MetadataFilter.eq(key, value));
        return this;
    }

    /** Adds a not-equal condition. */
    public MetadataFilterBuilder ne(String key, Object value) {
        filters.add(MetadataFilter.ne(key, value));
        return this;
    }

    /** Adds a greater-than condition. */
    public MetadataFilterBuilder gt(String key, Comparable<?> value) {
        filters.add(MetadataFilter.gt(key, value));
        return this;
    }

    /** Adds a greater-than-or-equal condition. */
    public MetadataFilterBuilder gte(String key, Comparable<?> value) {
        filters.add(MetadataFilter.gte(key, value));
        return this;
    }

    /** Adds a less-than condition. */
    public MetadataFilterBuilder lt(String key, Comparable<?> value) {
        filters.add(MetadataFilter.lt(key, value));
        return this;
    }

    /** Adds a less-than-or-equal condition. */
    public MetadataFilterBuilder lte(String key, Comparable<?> value) {
        filters.add(MetadataFilter.lte(key, value));
        return this;
    }

    /** Adds an in-collection condition. */
    public MetadataFilterBuilder in(String key, Collection<?> values) {
        filters.add(MetadataFilter.in(key, values));
        return this;
    }

    /** Adds a not-in-collection condition. */
    public MetadataFilterBuilder notIn(String key, Collection<?> values) {
        filters.add(MetadataFilter.notIn(key, values));
        return this;
    }

    /** Adds an is-null condition. */
    public MetadataFilterBuilder isNull(String key) {
        filters.add(MetadataFilter.isNull(key));
        return this;
    }

    /** Adds an is-not-null condition. */
    public MetadataFilterBuilder isNotNull(String key) {
        filters.add(MetadataFilter.isNotNull(key));
        return this;
    }

    /** Adds an arbitrary {@link MetadataFilter} expression. */
    public MetadataFilterBuilder filter(MetadataFilter filter) {
        filters.add(filter);
        return this;
    }

    /**
     * Builds the composed {@link MetadataFilter}.
     * Returns {@link MetadataFilter#matchAll()} if no conditions were added.
     */
    public MetadataFilter build() {
        if (filters.isEmpty()) return MetadataFilter.matchAll();
        MetadataFilter[] arr = filters.toArray(new MetadataFilter[0]);
        return mode == Mode.AND ? MetadataFilter.and(arr) : MetadataFilter.or(arr);
    }
}
