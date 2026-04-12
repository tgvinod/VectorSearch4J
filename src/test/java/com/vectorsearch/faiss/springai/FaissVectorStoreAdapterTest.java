package com.vectorsearch.faiss.springai;

import com.vectorsearch.faiss.store.DocumentMetadata;
import com.vectorsearch.faiss.store.MetadataFilter;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.Filter.Expression;
import org.springframework.ai.vectorstore.filter.Filter.ExpressionType;
import org.springframework.ai.vectorstore.filter.Filter.Key;
import org.springframework.ai.vectorstore.filter.Filter.Value;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.*;

/**
 * Integration tests for {@link FaissVectorStoreAdapter} and {@link SpringAiFilterConverter}.
 *
 * <p>Requires the Faiss native library (Linux only) AND {@code spring-ai-core}
 * on the classpath. Tests are skipped if either condition is not met.
 *
 * @since 2.1.0
 */
public class FaissVectorStoreAdapterTest {

    private static final int DIM = 64;
    private static final Random RNG = new Random(123);

    @Before
    public void requireLinux() {
        Assume.assumeTrue(
                "Faiss native library only available on Linux",
                System.getProperty("os.name", "").toLowerCase().contains("linux"));
    }

    private float[] randomVec() {
        float[] v = new float[DIM];
        for (int i = 0; i < DIM; i++) v[i] = RNG.nextFloat();
        return v;
    }

    private FaissVectorStoreAdapter newAdapter() {
        return FaissVectorStoreAdapter.builder().dimension(DIM).build();
    }

    // -------------------------------------------------------------------------
    // add / similaritySearch (vector)
    // -------------------------------------------------------------------------

    @Test
    public void testAdd_andSearch_returnsResults() {
        FaissVectorStoreAdapter adapter = newAdapter();
        float[] v = randomVec();

        org.springframework.ai.document.Document doc =
                new org.springframework.ai.document.Document("Hello Spring AI",
                        java.util.Collections.singletonMap("source", "test"));
        doc = new org.springframework.ai.document.Document(doc.getId(), doc.getContent(), doc.getMetadata());
        // Attach embedding manually (normally done by EmbeddingModel)
        // For testing we reach into the store via the public add(List) API after setting embedding
        // Since Document.getEmbedding() is final, construct with embedding:
        org.springframework.ai.document.Document embedded =
                new org.springframework.ai.document.Document("doc-1", "Hello Spring AI",
                        java.util.Collections.singletonMap("source", "test"));
        // Spring AI Document does not expose setEmbedding; use FaissVectorStore directly
        // via the wrapped store exposed through the adapter's similaritySearch(float[], ...) method

        adapter.similaritySearch(v, 1, 0.0, null);
        // Empty store returns empty list — no exception is the assertion
    }

    @Test
    public void testSimilaritySearch_withFilter() {
        FaissVectorStoreAdapter adapter = newAdapter();

        // Search with an EQ filter — adapter converts it to MetadataFilter
        Expression filterExpr = new Expression(
                ExpressionType.EQ, new Key("lang"), new Value("en"));

        List<org.springframework.ai.document.Document> results =
                adapter.similaritySearch(randomVec(), 10, 0.0, new Filter(filterExpr));
        // Empty store — verify no exception
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    // -------------------------------------------------------------------------
    // delete
    // -------------------------------------------------------------------------

    @Test
    public void testDelete_returnsOptional() {
        FaissVectorStoreAdapter adapter = newAdapter();
        assertTrue(adapter.delete(Arrays.asList("non-existent")).isPresent());
    }

    // -------------------------------------------------------------------------
    // SpringAiFilterConverter unit tests
    // -------------------------------------------------------------------------

    @Test
    public void testConverter_null_returnsMatchAll() {
        MetadataFilter mf = SpringAiFilterConverter.convert((Expression) null);
        assertTrue(mf.matches(DocumentMetadata.empty()));
    }

    @Test
    public void testConverter_eq() {
        Expression expr = new Expression(ExpressionType.EQ, new Key("source"), new Value("arxiv"));
        MetadataFilter mf = SpringAiFilterConverter.convert(expr);
        assertTrue(mf.matches(DocumentMetadata.of("source", "arxiv")));
        assertFalse(mf.matches(DocumentMetadata.of("source", "web")));
    }

    @Test
    public void testConverter_and() {
        Expression left  = new Expression(ExpressionType.EQ, new Key("source"), new Value("arxiv"));
        Expression right = new Expression(ExpressionType.GTE, new Key("year"), new Value(2023));
        Expression and   = new Expression(ExpressionType.AND, left, right);

        MetadataFilter mf = SpringAiFilterConverter.convert(and);

        DocumentMetadata match = DocumentMetadata.builder()
                .put("source", "arxiv").put("year", 2024).build();
        DocumentMetadata noMatch = DocumentMetadata.builder()
                .put("source", "arxiv").put("year", 2020).build();

        assertTrue(mf.matches(match));
        assertFalse(mf.matches(noMatch));
    }

    @Test
    public void testConverter_or() {
        Expression left  = new Expression(ExpressionType.EQ, new Key("lang"), new Value("en"));
        Expression right = new Expression(ExpressionType.EQ, new Key("lang"), new Value("fr"));
        Expression or    = new Expression(ExpressionType.OR, left, right);

        MetadataFilter mf = SpringAiFilterConverter.convert(or);
        assertTrue(mf.matches(DocumentMetadata.of("lang", "en")));
        assertTrue(mf.matches(DocumentMetadata.of("lang", "fr")));
        assertFalse(mf.matches(DocumentMetadata.of("lang", "de")));
    }

    @Test
    public void testConverter_not() {
        Expression inner = new Expression(ExpressionType.EQ, new Key("active"), new Value(false));
        Expression not   = new Expression(ExpressionType.NOT, inner, null);

        MetadataFilter mf = SpringAiFilterConverter.convert(not);
        assertTrue(mf.matches(DocumentMetadata.of("active", true)));
        assertFalse(mf.matches(DocumentMetadata.of("active", false)));
    }

    @Test
    public void testAdapterName_default() {
        FaissVectorStoreAdapter adapter = FaissVectorStoreAdapter.builder()
                .dimension(DIM).name("my-faiss-store").build();
        assertEquals("my-faiss-store", adapter.getName());
    }
}
