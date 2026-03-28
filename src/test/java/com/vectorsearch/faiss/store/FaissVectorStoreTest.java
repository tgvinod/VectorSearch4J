package com.vectorsearch.faiss.store;

import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.*;

/**
 * Integration tests for {@link FaissVectorStore}.
 *
 * <p>These tests require the Faiss native library and therefore only run on Linux.
 * On other platforms the tests are silently skipped via {@link Assume}.
 *
 * @since 2.1.0
 */
public class FaissVectorStoreTest {

    private static final int DIM = 64;
    private static final Random RNG = new Random(7);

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

    private FaissVectorStore newStore() {
        return FaissVectorStore.builder().dimension(DIM).build();
    }

    // -------------------------------------------------------------------------
    // Basic add / search
    // -------------------------------------------------------------------------

    @Test
    public void testAddAndSearch_returnsNonEmpty() {
        try (FaissVectorStore store = newStore()) {
            float[] v = randomVec();
            store.add(Document.builder().embedding(v).content("hello").build());
            assertEquals(1L, store.size());

            List<SearchResult> results = store.search(v, 1);
            assertFalse(results.isEmpty());
            assertEquals("hello", results.get(0).getDocument().getContent());
        }
    }

    @Test
    public void testBatchAdd() {
        try (FaissVectorStore store = newStore()) {
            List<Document> docs = Arrays.asList(
                    Document.builder().embedding(randomVec()).content("doc1").build(),
                    Document.builder().embedding(randomVec()).content("doc2").build(),
                    Document.builder().embedding(randomVec()).content("doc3").build());
            store.add(docs);
            assertEquals(3L, store.size());
        }
    }

    @Test
    public void testDimensionValidation() {
        try (FaissVectorStore store = newStore()) {
            float[] wrong = new float[DIM + 1];
            try {
                store.add(Document.builder().embedding(wrong).build());
                fail("Expected IllegalArgumentException");
            } catch (IllegalArgumentException expected) {
                assertTrue(expected.getMessage().contains("dimension"));
            }
        }
    }

    // -------------------------------------------------------------------------
    // Metadata filtering
    // -------------------------------------------------------------------------

    @Test
    public void testFilter_eq_returnOnlyMatching() {
        try (FaissVectorStore store = newStore()) {
            float[] base = randomVec();
            store.add(Document.builder()
                    .embedding(base).content("arxiv paper")
                    .metadata("source", "arxiv").build());
            store.add(Document.builder()
                    .embedding(randomVec()).content("web article")
                    .metadata("source", "web").build());
            store.add(Document.builder()
                    .embedding(randomVec()).content("another arxiv paper")
                    .metadata("source", "arxiv").build());

            SearchRequest req = SearchRequest.builder()
                    .queryEmbedding(base)
                    .topK(10)
                    .filter(MetadataFilter.eq("source", "arxiv"))
                    .build();

            List<SearchResult> results = store.search(req);
            assertEquals(2, results.size());
            results.forEach(r ->
                assertEquals("arxiv", r.getDocument().getMetadata().getString("source").orElse("")));
        }
    }

    @Test
    public void testFilter_gte_numericRange() {
        try (FaissVectorStore store = newStore()) {
            for (int year = 2020; year <= 2024; year++) {
                store.add(Document.builder()
                        .embedding(randomVec())
                        .metadata("year", year)
                        .build());
            }

            SearchRequest req = SearchRequest.builder()
                    .queryEmbedding(randomVec())
                    .topK(10)
                    .filter(MetadataFilter.gte("year", 2023))
                    .build();

            List<SearchResult> results = store.search(req);
            assertEquals(2, results.size());
            results.forEach(r -> {
                int y = r.getDocument().getMetadata().getInteger("year").orElse(0);
                assertTrue(y >= 2023);
            });
        }
    }

    @Test
    public void testFilter_and_composite() {
        try (FaissVectorStore store = newStore()) {
            store.add(Document.builder().embedding(randomVec())
                    .metadata("source", "arxiv").metadata("year", 2024).build());
            store.add(Document.builder().embedding(randomVec())
                    .metadata("source", "arxiv").metadata("year", 2020).build());
            store.add(Document.builder().embedding(randomVec())
                    .metadata("source", "web").metadata("year", 2024).build());

            MetadataFilter filter = MetadataFilter.and(
                    MetadataFilter.eq("source", "arxiv"),
                    MetadataFilter.gte("year", 2023));

            List<SearchResult> results = store.search(SearchRequest.builder()
                    .queryEmbedding(randomVec()).topK(10).filter(filter).build());

            assertEquals(1, results.size());
        }
    }

    @Test
    public void testFilter_in() {
        try (FaissVectorStore store = newStore()) {
            store.add(Document.builder().embedding(randomVec())
                    .metadata("lang", "en").build());
            store.add(Document.builder().embedding(randomVec())
                    .metadata("lang", "fr").build());
            store.add(Document.builder().embedding(randomVec())
                    .metadata("lang", "de").build());

            MetadataFilter filter = MetadataFilter.in("lang", Arrays.asList("en", "fr"));
            List<SearchResult> results = store.search(SearchRequest.builder()
                    .queryEmbedding(randomVec()).topK(10).filter(filter).build());

            assertEquals(2, results.size());
        }
    }

    @Test
    public void testNoFilter_returnsAll() {
        try (FaissVectorStore store = newStore()) {
            store.add(Arrays.asList(
                    Document.builder().embedding(randomVec()).build(),
                    Document.builder().embedding(randomVec()).build(),
                    Document.builder().embedding(randomVec()).build()));

            List<SearchResult> results = store.search(randomVec(), 10);
            assertEquals(3, results.size());
        }
    }

    // -------------------------------------------------------------------------
    // Delete
    // -------------------------------------------------------------------------

    @Test
    public void testDelete_removesDocument() {
        try (FaissVectorStore store = newStore()) {
            Document doc = Document.builder()
                    .id("to-delete").embedding(randomVec()).content("bye").build();
            store.add(doc);
            assertEquals(1L, store.size());

            boolean removed = store.delete("to-delete");
            assertTrue(removed);
            assertEquals(0L, store.size());
        }
    }

    @Test
    public void testDelete_nonExistentReturnsFalse() {
        try (FaissVectorStore store = newStore()) {
            assertFalse(store.delete("ghost-id"));
        }
    }

    @Test
    public void testBatchDelete() {
        try (FaissVectorStore store = newStore()) {
            store.add(Arrays.asList(
                    Document.builder().id("a").embedding(randomVec()).build(),
                    Document.builder().id("b").embedding(randomVec()).build(),
                    Document.builder().id("c").embedding(randomVec()).build()));

            int count = store.delete(Arrays.asList("a", "c"));
            assertEquals(2, count);
            assertEquals(1L, store.size());
        }
    }

    // -------------------------------------------------------------------------
    // VectorStoreBuilder shortcuts
    // -------------------------------------------------------------------------

    @Test
    public void testVectorStoreBuilder_flatL2() {
        try (FaissVectorStore store = VectorStoreBuilder.flatL2(DIM)) {
            assertEquals(DIM, store.getDimension());
            assertEquals(0L, store.size());
        }
    }

    @Test
    public void testVectorStoreBuilder_hnsw() {
        try (FaissVectorStore store = VectorStoreBuilder.hnsw(DIM, 16)) {
            store.add(Document.builder().embedding(randomVec()).build());
            assertEquals(1L, store.size());
        }
    }
}
