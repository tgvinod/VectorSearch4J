package com.vectorsearch.faiss.store;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable, typed container for document metadata key-value pairs.
 *
 * <p>Values may be any {@link Object} but are typically strings, numbers, or booleans
 * for JSON compatibility. Type-safe accessors are provided for common types.
 *
 * <pre>{@code
 * DocumentMetadata meta = DocumentMetadata.builder()
 *     .put("source", "arxiv")
 *     .put("year",   2024)
 *     .put("active", true)
 *     .build();
 *
 * meta.getString("source");  // Optional.of("arxiv")
 * meta.getInteger("year");   // Optional.of(2024)
 * }</pre>
 *
 * @since 2.1.0
 */
public final class DocumentMetadata {

    private static final DocumentMetadata EMPTY = new DocumentMetadata(Collections.emptyMap());

    private final Map<String, Object> map;

    private DocumentMetadata(Map<String, Object> map) {
        this.map = Collections.unmodifiableMap(new LinkedHashMap<>(map));
    }

    /** Returns the singleton empty instance. */
    public static DocumentMetadata empty() { return EMPTY; }

    /** Creates a {@link DocumentMetadata} from the given map (copied defensively). */
    public static DocumentMetadata of(Map<String, Object> map) {
        if (map == null || map.isEmpty()) return EMPTY;
        return new DocumentMetadata(map);
    }

    /** Creates a single-entry instance. */
    public static DocumentMetadata of(String key, Object value) {
        return new DocumentMetadata(Collections.singletonMap(key, value));
    }

    /** Returns a new {@link Builder}. */
    public static Builder builder() { return new Builder(); }

    /** Returns the underlying map (unmodifiable). */
    public Map<String, Object> toMap() { return map; }

    /** Returns true if the given key is present. */
    public boolean containsKey(String key) { return map.containsKey(key); }

    /** Returns the raw value for the key, or {@code null}. */
    public Object get(String key) { return map.get(key); }

    /** Returns the string value for the key, if present and of type String. */
    public Optional<String> getString(String key) {
        Object v = map.get(key);
        return v instanceof String ? Optional.of((String) v) : Optional.empty();
    }

    /** Returns the integer value for the key, coercing from any {@link Number}. */
    public Optional<Integer> getInteger(String key) {
        Object v = map.get(key);
        if (v instanceof Integer) return Optional.of((Integer) v);
        if (v instanceof Number) return Optional.of(((Number) v).intValue());
        return Optional.empty();
    }

    /** Returns the long value for the key, coercing from any {@link Number}. */
    public Optional<Long> getLong(String key) {
        Object v = map.get(key);
        if (v instanceof Long) return Optional.of((Long) v);
        if (v instanceof Number) return Optional.of(((Number) v).longValue());
        return Optional.empty();
    }

    /** Returns the double value for the key, coercing from any {@link Number}. */
    public Optional<Double> getDouble(String key) {
        Object v = map.get(key);
        if (v instanceof Double) return Optional.of((Double) v);
        if (v instanceof Number) return Optional.of(((Number) v).doubleValue());
        return Optional.empty();
    }

    /** Returns the boolean value for the key, if present and of type Boolean. */
    public Optional<Boolean> getBoolean(String key) {
        Object v = map.get(key);
        return v instanceof Boolean ? Optional.of((Boolean) v) : Optional.empty();
    }

    /** Returns true if there are no metadata entries. */
    public boolean isEmpty() { return map.isEmpty(); }

    /** Returns the number of entries. */
    public int size() { return map.size(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DocumentMetadata)) return false;
        return Objects.equals(map, ((DocumentMetadata) o).map);
    }

    @Override
    public int hashCode() { return Objects.hash(map); }

    @Override
    public String toString() { return "DocumentMetadata" + map; }

    /** Fluent builder for {@link DocumentMetadata}. */
    public static final class Builder {
        private final LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        private Builder() {}

        /** Adds a key-value pair. */
        public Builder put(String key, Object value) { map.put(key, value); return this; }

        /** Adds all entries from the given map. */
        public Builder putAll(Map<String, Object> entries) { map.putAll(entries); return this; }

        /** Builds the {@link DocumentMetadata}. */
        public DocumentMetadata build() { return DocumentMetadata.of(map); }
    }
}
