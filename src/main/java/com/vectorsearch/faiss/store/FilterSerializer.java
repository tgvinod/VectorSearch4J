package com.vectorsearch.faiss.store;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Converts {@link MetadataFilter} expressions to/from a plain {@link Map} representation
 * suitable for JSON serialization (e.g., via Jackson or Gson).
 *
 * <p>The serialized format is a nested map with {@code "type"} discriminators:
 * <pre>
 * {
 *   "type": "AND",
 *   "filters": [
 *     {"type": "EQ", "key": "source", "value": "arxiv"},
 *     {"type": "GTE", "key": "year", "value": 2023}
 *   ]
 * }
 * </pre>
 *
 * <p><strong>Note:</strong> Only filters created via {@link MetadataFilter} static factories
 * or {@link MetadataFilterBuilder} can be serialized. Custom lambda filters cannot.
 *
 * @since 2.1.0
 */
public final class FilterSerializer {

    private FilterSerializer() {}

    /**
     * Deserializes a filter from a plain map (as produced by {@link #toMap(SerializableFilter)}).
     *
     * @param map the serialized representation
     * @return the reconstructed filter
     * @throws IllegalArgumentException if the map structure is not recognized
     */
    @SuppressWarnings("unchecked")
    public static MetadataFilter fromMap(Map<String, Object> map) {
        String type = (String) map.get("type");
        if (type == null) throw new IllegalArgumentException("Missing 'type' field in filter map");

        switch (type.toUpperCase()) {
            case "EQ":    return MetadataFilter.eq((String) map.get("key"), map.get("value"));
            case "NE":    return MetadataFilter.ne((String) map.get("key"), map.get("value"));
            case "GT":    return MetadataFilter.gt((String) map.get("key"), (Comparable<?>) map.get("value"));
            case "GTE":   return MetadataFilter.gte((String) map.get("key"), (Comparable<?>) map.get("value"));
            case "LT":    return MetadataFilter.lt((String) map.get("key"), (Comparable<?>) map.get("value"));
            case "LTE":   return MetadataFilter.lte((String) map.get("key"), (Comparable<?>) map.get("value"));
            case "IN":    return MetadataFilter.in((String) map.get("key"), (Collection<?>) map.get("values"));
            case "NOT_IN":return MetadataFilter.notIn((String) map.get("key"), (Collection<?>) map.get("values"));
            case "IS_NULL":     return MetadataFilter.isNull((String) map.get("key"));
            case "IS_NOT_NULL": return MetadataFilter.isNotNull((String) map.get("key"));
            case "MATCH_ALL":   return MetadataFilter.matchAll();
            case "AND": {
                List<Map<String, Object>> children = (List<Map<String, Object>>) map.get("filters");
                MetadataFilter[] parts = children.stream()
                        .map(FilterSerializer::fromMap)
                        .toArray(MetadataFilter[]::new);
                return MetadataFilter.and(parts);
            }
            case "OR": {
                List<Map<String, Object>> children = (List<Map<String, Object>>) map.get("filters");
                MetadataFilter[] parts = children.stream()
                        .map(FilterSerializer::fromMap)
                        .toArray(MetadataFilter[]::new);
                return MetadataFilter.or(parts);
            }
            case "NOT": {
                Map<String, Object> child = (Map<String, Object>) map.get("filter");
                return MetadataFilter.not(fromMap(child));
            }
            default:
                throw new IllegalArgumentException("Unknown filter type: " + type);
        }
    }

    /**
     * Serializes a {@link SerializableFilter} to a plain map.
     *
     * @param filter the filter to serialize
     * @return a plain-map representation
     */
    public static Map<String, Object> toMap(SerializableFilter filter) {
        return filter.toMap();
    }

    // -------------------------------------------------------------------------
    // Serializable filter wrappers
    // -------------------------------------------------------------------------

    /**
     * A {@link MetadataFilter} that also carries its serialized structure.
     * Produced by the factory methods on this class.
     */
    public interface SerializableFilter extends MetadataFilter {
        /** Returns the plain-map representation of this filter. */
        Map<String, Object> toMap();
    }

    /** Creates a serializable equality filter. */
    public static SerializableFilter eq(String key, Object value) {
        MetadataFilter delegate = MetadataFilter.eq(key, value);
        return new SerializableFilter() {
            @Override public boolean matches(DocumentMetadata m) { return delegate.matches(m); }
            @Override public Map<String, Object> toMap() {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("type", "EQ"); m.put("key", key); m.put("value", value);
                return m;
            }
        };
    }

    /** Creates a serializable not-equal filter. */
    public static SerializableFilter ne(String key, Object value) {
        MetadataFilter delegate = MetadataFilter.ne(key, value);
        return new SerializableFilter() {
            @Override public boolean matches(DocumentMetadata m) { return delegate.matches(m); }
            @Override public Map<String, Object> toMap() {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("type", "NE"); m.put("key", key); m.put("value", value);
                return m;
            }
        };
    }

    /** Creates a serializable AND filter over a list of serializable children. */
    public static SerializableFilter and(SerializableFilter... filters) {
        MetadataFilter delegate = MetadataFilter.and(filters);
        return new SerializableFilter() {
            @Override public boolean matches(DocumentMetadata m) { return delegate.matches(m); }
            @Override public Map<String, Object> toMap() {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("type", "AND");
                List<Map<String, Object>> children = new ArrayList<>();
                for (SerializableFilter f : filters) children.add(f.toMap());
                m.put("filters", children);
                return m;
            }
        };
    }

    /** Creates a serializable OR filter over a list of serializable children. */
    public static SerializableFilter or(SerializableFilter... filters) {
        MetadataFilter delegate = MetadataFilter.or(filters);
        return new SerializableFilter() {
            @Override public boolean matches(DocumentMetadata m) { return delegate.matches(m); }
            @Override public Map<String, Object> toMap() {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("type", "OR");
                List<Map<String, Object>> children = new ArrayList<>();
                for (SerializableFilter f : filters) children.add(f.toMap());
                m.put("filters", children);
                return m;
            }
        };
    }
}
