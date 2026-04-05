package com.vectorsearch.faiss.langchain4j;

import com.vectorsearch.faiss.store.MetadataFilter;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.filter.comparison.IsEqualTo;
import dev.langchain4j.store.embedding.filter.comparison.IsGreaterThanOrEqualTo;
import dev.langchain4j.store.embedding.filter.logical.And;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.*;

/**
 * Integration tests for {@link FaissEmbeddingStore}.
 *
 * <p>Requires the Faiss native library (Linux only) AND {@code langchain4j-core}
 * on the classpath. Tests are skipped if either condition is not met.
 *
 * @since 2.1.0
 */
public class FaissEmbeddingStoreTest {

    private static final int DIM = 64;
    private static final Random RNG = new Random(99);

    @Before
    public void requireLinux() {
        Assume.assumeTrue(
                "Faiss native library only available on Linux",
                System.getProperty("os.name", "").toLowerCase().contains("linux"));
    }

    private Embedding randomEmbedding() {
        float[] v = new float[DIM];
        for (int i = 0; i < DIM; i++) v[i] = RNG.nextFloat();
        return Embedding.from(v);
    }

    private FaissEmbeddingStore newStore() {
        return FaissEmbeddingStore.withDimension(DIM);
    }

    // -------------------------------------------------------------------------
    // add / search (basic)
    // -------------------------------------------------------------------------

    @Test
    public void testAdd_singleEmbedding() {
        FaissEmbeddingStore store = newStore();
        String id = store.add(randomEmbedding());
        assertNotNull(id);
    }

    @Test
    public void testAdd_withTextSegment_andSearch() {
        FaissEmbeddingStore store = newStore();
        Embedding emb = randomEmbedding();
        TextSegment seg = TextSegment.from("The quick brown fox");
        store.add(emb, seg);

        EmbeddingSearchRequest req = EmbeddingSearchRequest.builder()
                .queryEmbedding(emb)
                .maxResults(1)
                .build();

        EmbeddingSearchResult<TextSegment> result = store.search(req);
        assertFalse(result.matches().isEmpty());
        assertEquals("The quick brown fox", result.matches().get(0).embedded().text());
    }

    @Test
    public void testAddAll_batchSegments() {
        FaissEmbeddingStore store = newStore();
        List<Embedding> embs = Arrays.asList(randomEmbedding(), randomEmbedding(), randomEmbedding());
        List<TextSegment> segs = Arrays.asList(
                TextSegment.from("A"), TextSegment.from("B"), TextSegment.from("C"));

        List<String> ids = store.addAll(embs, segs);
        assertEquals(3, ids.size());
    }

    // -------------------------------------------------------------------------
    // search with LangChain4j filters
    // -------------------------------------------------------------------------

    @Test
    public void testSearch_withEqFilter() {
        FaissEmbeddingStore store = newStore();
        Embedding e1 = randomEmbedding();
        Embedding e2 = randomEmbedding();

        dev.langchain4j.data.document.Metadata m1 = dev.langchain4j.data.document.Metadata.from(
                java.util.Collections.singletonMap("source", "arxiv"));
        dev.langchain4j.data.document.Metadata m2 = dev.langchain4j.data.document.Metadata.from(
                java.util.Collections.singletonMap("source", "web"));

        store.add(e1, TextSegment.from("arxiv paper", m1));
        store.add(e2, TextSegment.from("web page", m2));

        IsEqualTo filter = new IsEqualTo("source", "arxiv");
        EmbeddingSearchRequest req = EmbeddingSearchRequest.builder()
                .queryEmbedding(e1)
                .maxResults(10)
                .filter(filter)
                .build();

        EmbeddingSearchResult<TextSegment> result = store.search(req);
        assertEquals(1, result.matches().size());
        assertEquals("arxiv paper", result.matches().get(0).embedded().text());
    }

    @Test
    public void testSearch_withAndFilter() {
        FaissEmbeddingStore store = newStore();

        java.util.Map<String, String> meta1 = new java.util.HashMap<>();
        meta1.put("source", "arxiv");
        meta1.put("year", "2024");
        java.util.Map<String, String> meta2 = new java.util.HashMap<>();
        meta2.put("source", "arxiv");
        meta2.put("year", "2019");

        store.add(randomEmbedding(), TextSegment.from("recent",
                dev.langchain4j.data.document.Metadata.from(meta1)));
        store.add(randomEmbedding(), TextSegment.from("old",
                dev.langchain4j.data.document.Metadata.from(meta2)));

        And filter = new And(
                new IsEqualTo("source", "arxiv"),
                new IsGreaterThanOrEqualTo("year", "2023"));

        EmbeddingSearchResult<TextSegment> result = store.search(
                EmbeddingSearchRequest.builder()
                        .queryEmbedding(randomEmbedding())
                        .maxResults(10)
                        .filter(filter)
                        .build());

        assertEquals(1, result.matches().size());
        assertEquals("recent", result.matches().get(0).embedded().text());
    }

    // -------------------------------------------------------------------------
    // remove
    // -------------------------------------------------------------------------

    @Test
    public void testRemove_byId() {
        FaissEmbeddingStore store = newStore();
        String id = store.add(randomEmbedding(), TextSegment.from("to remove"));

        store.remove(id);

        EmbeddingSearchResult<TextSegment> result = store.search(
                EmbeddingSearchRequest.builder()
                        .queryEmbedding(randomEmbedding())
                        .maxResults(10)
                        .build());
        assertTrue(result.matches().isEmpty());
    }

    // -------------------------------------------------------------------------
    // LangChain4jFilterConverter unit tests
    // -------------------------------------------------------------------------

    @Test
    public void testFilterConverter_null_returnsMatchAll() {
        MetadataFilter mf = LangChain4jFilterConverter.convert(null);
        assertTrue(mf.matches(com.vectorsearch.faiss.store.DocumentMetadata.empty()));
    }

    @Test
    public void testFilterConverter_eq() {
        MetadataFilter mf = LangChain4jFilterConverter.convert(new IsEqualTo("k", "v"));
        assertTrue(mf.matches(com.vectorsearch.faiss.store.DocumentMetadata.of("k", "v")));
        assertFalse(mf.matches(com.vectorsearch.faiss.store.DocumentMetadata.of("k", "x")));
    }
}
