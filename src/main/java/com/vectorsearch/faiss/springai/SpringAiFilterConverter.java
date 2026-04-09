package com.vectorsearch.faiss.springai;

import com.vectorsearch.faiss.store.MetadataFilter;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.Filter.Expression;
import org.springframework.ai.vectorstore.filter.Filter.ExpressionType;
import org.springframework.ai.vectorstore.filter.Filter.Group;
import org.springframework.ai.vectorstore.filter.Filter.Key;
import org.springframework.ai.vectorstore.filter.Filter.Value;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Converts Spring AI {@link Expression} filter trees into
 * VectorSearch4J {@link MetadataFilter} predicates.
 *
 * <p>Supported expression types:
 * <ul>
 *   <li>{@code EQ}, {@code NE}</li>
 *   <li>{@code GT}, {@code GTE}, {@code LT}, {@code LTE}</li>
 *   <li>{@code IN}, {@code NIN}</li>
 *   <li>{@code AND}, {@code OR}, {@code NOT}</li>
 * </ul>
 *
 * @since 2.1.0
 */
public final class SpringAiFilterConverter {

    private SpringAiFilterConverter() {}

    /**
     * Converts a Spring AI filter {@link Expression} to a {@link MetadataFilter}.
     *
     * @param expression the Spring AI filter expression; may be {@code null}
     * @return equivalent {@link MetadataFilter}, or {@link MetadataFilter#matchAll()} if null
     */
    public static MetadataFilter convert(Expression expression) {
        if (expression == null) return MetadataFilter.matchAll();

        String key = extractKey(expression.left());
        ExpressionType type = expression.type();

        switch (type) {
            case EQ:  return MetadataFilter.eq(key, extractValue(expression.right()));
            case NE:  return MetadataFilter.ne(key, extractValue(expression.right()));
            case GT:  return MetadataFilter.gt(key, (Comparable<?>) extractValue(expression.right()));
            case GTE: return MetadataFilter.gte(key, (Comparable<?>) extractValue(expression.right()));
            case LT:  return MetadataFilter.lt(key, (Comparable<?>) extractValue(expression.right()));
            case LTE: return MetadataFilter.lte(key, (Comparable<?>) extractValue(expression.right()));
            case IN:  return MetadataFilter.in(key, extractValues(expression.right()));
            case NIN: return MetadataFilter.notIn(key, extractValues(expression.right()));
            case AND: return MetadataFilter.and(
                    convert((Expression) expression.left()),
                    convert((Expression) expression.right()));
            case OR:  return MetadataFilter.or(
                    convert((Expression) expression.left()),
                    convert((Expression) expression.right()));
            case NOT: return MetadataFilter.not(convert((Expression) expression.left()));
            default:
                throw new IllegalArgumentException("Unsupported Spring AI filter type: " + type);
        }
    }

    /**
     * Convenience overload that accepts a Spring AI {@link Filter} (wraps an Expression).
     *
     * @param filter the Spring AI filter; may be {@code null}
     * @return equivalent {@link MetadataFilter}
     */
    public static MetadataFilter convert(Filter filter) {
        if (filter == null) return MetadataFilter.matchAll();
        return convert(filter.expression());
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static String extractKey(Object operand) {
        if (operand instanceof Key) return ((Key) operand).key();
        throw new IllegalArgumentException(
                "Expected Filter.Key operand but got: " + operand.getClass().getSimpleName());
    }

    private static Object extractValue(Object operand) {
        if (operand instanceof Value) return ((Value) operand).value();
        throw new IllegalArgumentException(
                "Expected Filter.Value operand but got: " + operand.getClass().getSimpleName());
    }

    @SuppressWarnings("unchecked")
    private static Collection<?> extractValues(Object operand) {
        Object v = extractValue(operand);
        if (v instanceof Collection) return (Collection<?>) v;
        if (v instanceof List) return (List<?>) v;
        throw new IllegalArgumentException(
                "Expected a collection value for IN/NIN but got: " + v.getClass().getSimpleName());
    }
}
