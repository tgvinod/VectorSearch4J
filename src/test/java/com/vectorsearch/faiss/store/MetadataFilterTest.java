package com.vectorsearch.faiss.store;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link MetadataFilter} predicates and {@link MetadataFilterBuilder}.
 *
 * <p>These tests run on all platforms (no Faiss native library required).
 *
 * @since 2.1.0
 */
public class MetadataFilterTest {

    private DocumentMetadata meta(String key, Object value) {
        return DocumentMetadata.of(key, value);
    }

    private DocumentMetadata metaMulti() {
        return DocumentMetadata.builder()
                .put("source", "arxiv")
                .put("year", 2023)
                .put("score", 0.95)
                .put("active", true)
                .build();
    }

    // -------------------------------------------------------------------------
    // eq / ne
    // -------------------------------------------------------------------------

    @Test
    public void testEq_match() {
        assertTrue(MetadataFilter.eq("source", "arxiv").matches(meta("source", "arxiv")));
    }

    @Test
    public void testEq_noMatch() {
        assertFalse(MetadataFilter.eq("source", "web").matches(meta("source", "arxiv")));
    }

    @Test
    public void testEq_missingKey() {
        assertFalse(MetadataFilter.eq("missing", "v").matches(metaMulti()));
    }

    @Test
    public void testNe_match() {
        assertTrue(MetadataFilter.ne("source", "web").matches(meta("source", "arxiv")));
    }

    @Test
    public void testNe_noMatch() {
        assertFalse(MetadataFilter.ne("source", "arxiv").matches(meta("source", "arxiv")));
    }

    // -------------------------------------------------------------------------
    // gt / gte / lt / lte
    // -------------------------------------------------------------------------

    @Test
    public void testGt_match() {
        assertTrue(MetadataFilter.gt("year", 2022).matches(meta("year", 2023)));
    }

    @Test
    public void testGt_noMatch() {
        assertFalse(MetadataFilter.gt("year", 2023).matches(meta("year", 2023)));
    }

    @Test
    public void testGte_match() {
        assertTrue(MetadataFilter.gte("year", 2023).matches(meta("year", 2023)));
    }

    @Test
    public void testLt_match() {
        assertTrue(MetadataFilter.lt("year", 2025).matches(meta("year", 2023)));
    }

    @Test
    public void testLte_match() {
        assertTrue(MetadataFilter.lte("year", 2023).matches(meta("year", 2023)));
    }

    @Test
    public void testGt_nullValue() {
        assertFalse(MetadataFilter.gt("missing", 0).matches(metaMulti()));
    }

    // -------------------------------------------------------------------------
    // in / notIn
    // -------------------------------------------------------------------------

    @Test
    public void testIn_match() {
        List<String> sources = Arrays.asList("arxiv", "pubmed", "biorxiv");
        assertTrue(MetadataFilter.in("source", sources).matches(meta("source", "arxiv")));
    }

    @Test
    public void testIn_noMatch() {
        List<String> sources = Arrays.asList("pubmed", "biorxiv");
        assertFalse(MetadataFilter.in("source", sources).matches(meta("source", "arxiv")));
    }

    @Test
    public void testNotIn_match() {
        List<String> sources = Arrays.asList("pubmed", "biorxiv");
        assertTrue(MetadataFilter.notIn("source", sources).matches(meta("source", "arxiv")));
    }

    // -------------------------------------------------------------------------
    // isNull / isNotNull
    // -------------------------------------------------------------------------

    @Test
    public void testIsNull_missingKey() {
        assertTrue(MetadataFilter.isNull("unknown").matches(metaMulti()));
    }

    @Test
    public void testIsNotNull_presentKey() {
        assertTrue(MetadataFilter.isNotNull("source").matches(metaMulti()));
    }

    @Test
    public void testIsNotNull_missingKey() {
        assertFalse(MetadataFilter.isNotNull("unknown").matches(metaMulti()));
    }

    // -------------------------------------------------------------------------
    // and / or / not
    // -------------------------------------------------------------------------

    @Test
    public void testAnd_allMatch() {
        MetadataFilter f = MetadataFilter.and(
                MetadataFilter.eq("source", "arxiv"),
                MetadataFilter.gte("year", 2020),
                MetadataFilter.eq("active", true));
        assertTrue(f.matches(metaMulti()));
    }

    @Test
    public void testAnd_oneFailMatch() {
        MetadataFilter f = MetadataFilter.and(
                MetadataFilter.eq("source", "arxiv"),
                MetadataFilter.gt("year", 2025));
        assertFalse(f.matches(metaMulti()));
    }

    @Test
    public void testOr_oneMatch() {
        MetadataFilter f = MetadataFilter.or(
                MetadataFilter.eq("source", "web"),
                MetadataFilter.eq("source", "arxiv"));
        assertTrue(f.matches(metaMulti()));
    }

    @Test
    public void testOr_noneMatch() {
        MetadataFilter f = MetadataFilter.or(
                MetadataFilter.eq("source", "web"),
                MetadataFilter.gt("year", 2030));
        assertFalse(f.matches(metaMulti()));
    }

    @Test
    public void testNot_negates() {
        MetadataFilter f = MetadataFilter.not(MetadataFilter.eq("source", "web"));
        assertTrue(f.matches(meta("source", "arxiv")));
        assertFalse(f.matches(meta("source", "web")));
    }

    @Test
    public void testMatchAll() {
        assertTrue(MetadataFilter.matchAll().matches(DocumentMetadata.empty()));
        assertTrue(MetadataFilter.matchAll().matches(metaMulti()));
    }

    // -------------------------------------------------------------------------
    // MetadataFilterBuilder
    // -------------------------------------------------------------------------

    @Test
    public void testBuilder_andMode() {
        MetadataFilter f = MetadataFilterBuilder.newBuilder()
                .eq("source", "arxiv")
                .gte("year", 2020)
                .build();
        assertTrue(f.matches(metaMulti()));
    }

    @Test
    public void testBuilder_orMode() {
        MetadataFilter f = MetadataFilterBuilder.newBuilder()
                .orMode()
                .eq("source", "web")
                .eq("source", "arxiv")
                .build();
        assertTrue(f.matches(metaMulti()));
    }

    @Test
    public void testBuilder_empty_returnsMatchAll() {
        MetadataFilter f = MetadataFilterBuilder.newBuilder().build();
        assertTrue(f.matches(DocumentMetadata.empty()));
        assertTrue(f.matches(metaMulti()));
    }

    // -------------------------------------------------------------------------
    // DocumentMetadata typed accessors
    // -------------------------------------------------------------------------

    @Test
    public void testDocumentMetadata_typedAccessors() {
        DocumentMetadata m = metaMulti();
        assertTrue(m.getString("source").isPresent());
        assertTrue(m.getInteger("year").isPresent());
        assertTrue(m.getDouble("score").isPresent());
        assertTrue(m.getBoolean("active").isPresent());
        assertFalse(m.getString("year").isPresent()); // year is Integer, not String
    }

    @Test
    public void testDocumentMetadata_numberCoercion() {
        DocumentMetadata m = DocumentMetadata.of("n", 42);
        assertTrue(m.getLong("n").isPresent());
        assertTrue(m.getDouble("n").isPresent());
    }
}
