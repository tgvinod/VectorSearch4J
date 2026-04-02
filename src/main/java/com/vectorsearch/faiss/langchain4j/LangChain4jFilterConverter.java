package com.vectorsearch.faiss.langchain4j;

import com.vectorsearch.faiss.store.MetadataFilter;
import dev.langchain4j.store.embedding.filter.Filter;
import dev.langchain4j.store.embedding.filter.comparison.IsEqualTo;
import dev.langchain4j.store.embedding.filter.comparison.IsGreaterThan;
import dev.langchain4j.store.embedding.filter.comparison.IsGreaterThanOrEqualTo;
import dev.langchain4j.store.embedding.filter.comparison.IsIn;
import dev.langchain4j.store.embedding.filter.comparison.IsLessThan;
import dev.langchain4j.store.embedding.filter.comparison.IsLessThanOrEqualTo;
import dev.langchain4j.store.embedding.filter.comparison.IsNotEqualTo;
import dev.langchain4j.store.embedding.filter.comparison.IsNotIn;
import dev.langchain4j.store.embedding.filter.logical.And;
import dev.langchain4j.store.embedding.filter.logical.Not;
import dev.langchain4j.store.embedding.filter.logical.Or;

/**
 * Converts LangChain4j {@link Filter} expressions into
 * VectorSearch4J {@link MetadataFilter} predicates.
 *
 * <p>Supported LangChain4j filter types:
 * <ul>
 *   <li>{@link IsEqualTo}, {@link IsNotEqualTo}</li>
 *   <li>{@link IsGreaterThan}, {@link IsGreaterThanOrEqualTo}</li>
 *   <li>{@link IsLessThan}, {@link IsLessThanOrEqualTo}</li>
 *   <li>{@link IsIn}, {@link IsNotIn}</li>
 *   <li>{@link And}, {@link Or}, {@link Not}</li>
 * </ul>
 *
 * @since 2.1.0
 */
public final class LangChain4jFilterConverter {

    private LangChain4jFilterConverter() {}

    /**
     * Converts a LangChain4j {@link Filter} to a {@link MetadataFilter}.
     *
     * @param filter the LangChain4j filter; may be {@code null}
     * @return the equivalent {@link MetadataFilter}, or {@link MetadataFilter#matchAll()} if null
     * @throws IllegalArgumentException if an unsupported filter type is encountered
     */
    public static MetadataFilter convert(Filter filter) {
        if (filter == null) return MetadataFilter.matchAll();

        if (filter instanceof IsEqualTo) {
            IsEqualTo f = (IsEqualTo) filter;
            return MetadataFilter.eq(f.key(), f.comparisonValue());
        }
        if (filter instanceof IsNotEqualTo) {
            IsNotEqualTo f = (IsNotEqualTo) filter;
            return MetadataFilter.ne(f.key(), f.comparisonValue());
        }
        if (filter instanceof IsGreaterThan) {
            IsGreaterThan f = (IsGreaterThan) filter;
            return MetadataFilter.gt(f.key(), (Comparable<?>) f.comparisonValue());
        }
        if (filter instanceof IsGreaterThanOrEqualTo) {
            IsGreaterThanOrEqualTo f = (IsGreaterThanOrEqualTo) filter;
            return MetadataFilter.gte(f.key(), (Comparable<?>) f.comparisonValue());
        }
        if (filter instanceof IsLessThan) {
            IsLessThan f = (IsLessThan) filter;
            return MetadataFilter.lt(f.key(), (Comparable<?>) f.comparisonValue());
        }
        if (filter instanceof IsLessThanOrEqualTo) {
            IsLessThanOrEqualTo f = (IsLessThanOrEqualTo) filter;
            return MetadataFilter.lte(f.key(), (Comparable<?>) f.comparisonValue());
        }
        if (filter instanceof IsIn) {
            IsIn f = (IsIn) filter;
            return MetadataFilter.in(f.key(), f.comparisonValues());
        }
        if (filter instanceof IsNotIn) {
            IsNotIn f = (IsNotIn) filter;
            return MetadataFilter.notIn(f.key(), f.comparisonValues());
        }
        if (filter instanceof And) {
            And f = (And) filter;
            return MetadataFilter.and(convert(f.left()), convert(f.right()));
        }
        if (filter instanceof Or) {
            Or f = (Or) filter;
            return MetadataFilter.or(convert(f.left()), convert(f.right()));
        }
        if (filter instanceof Not) {
            Not f = (Not) filter;
            return MetadataFilter.not(convert(f.expression()));
        }
        throw new IllegalArgumentException(
                "Unsupported LangChain4j filter type: " + filter.getClass().getName());
    }
}
