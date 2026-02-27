package com.vectorsearch.faiss;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

import com.vectorsearch.faiss.swig.IndexFlatL2;
import com.vectorsearch.faiss.swig.floatArray;
import com.vectorsearch.faiss.swig.longArray;
import static com.vectorsearch.faiss.utils.IndexHelper.makeRandomFloatArray;

/**
 * Test case for concurrent search operations.
 * Verifies thread safety of index search operations.
 */
public class SixConcurrentSearch extends FaissTestCase {
    private static final Logger LOGGER = Logger.getLogger(SixConcurrentSearch.class.getName());
    private static final int dimension = 64;
    private static final int inputRowCount = 5000;
    private static final int queryRowCount = 100;
    private static final int NUM_THREADS = 10;
    private static final int SEARCHES_PER_THREAD = 5;

    @Override
    public void train() {
        // Not used in this test
    }

    @Override
    public void search() {
        // Not used in this test
    }

    @Test
    public void concurrentSearchTest() throws InterruptedException {
        LOGGER.info("****************************************************");
        LOGGER.info("Testing concurrent search operations...");

        // Create and populate index
        floatArray inputVectors = makeRandomFloatArray(inputRowCount, dimension, random);
        IndexFlatL2 index = new IndexFlatL2(dimension);
        index.add(inputRowCount, inputVectors.cast());
        LOGGER.info("Index created with " + index.getNtotal() + " vectors");

        // Prepare query vectors
        floatArray queryVectors = makeRandomFloatArray(queryRowCount, dimension, random);

        ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(NUM_THREADS * SEARCHES_PER_THREAD);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);
        List<Exception> exceptions = new ArrayList<>();

        // Create search tasks
        for (int threadId = 0; threadId < NUM_THREADS; threadId++) {
            final int tid = threadId;
            for (int searchId = 0; searchId < SEARCHES_PER_THREAD; searchId++) {
                final int sid = searchId;
                executor.submit(() -> {
                    try {
                        // Wait for all threads to be ready
                        startLatch.await();

                        // Perform search
                        final int k = 4;
                        floatArray distances = new floatArray(queryRowCount * k);
                        longArray indices = new longArray(queryRowCount * k);

                        index.search(queryRowCount, queryVectors.cast(), k, distances.cast(), indices.cast());

                        // Validate results - indices should be within valid range
                        boolean valid = true;
                        for (int i = 0; i < queryRowCount * k; i++) {
                            long idx = indices.getitem(i);
                            if (idx < -1 || idx >= inputRowCount) {
                                valid = false;
                                break;
                            }
                        }

                        if (valid) {
                            successCount.incrementAndGet();
                        } else {
                            errorCount.incrementAndGet();
                            LOGGER.warning("Thread " + tid + ", Search " + sid + ": Invalid indices found");
                        }

                    } catch (Exception e) {
                        errorCount.incrementAndGet();
                        synchronized (exceptions) {
                            exceptions.add(e);
                        }
                        LOGGER.severe("Thread " + tid + ", Search " + sid + " failed: " + e.getMessage());
                    } finally {
                        endLatch.countDown();
                    }
                });
            }
        }

        // Start all threads simultaneously
        LOGGER.info("Starting " + (NUM_THREADS * SEARCHES_PER_THREAD) + " concurrent searches...");
        startLatch.countDown();

        // Wait for all tasks to complete
        boolean finished = endLatch.await(30, TimeUnit.SECONDS);
        assertTrue("All searches should complete within timeout", finished);

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        // Report results
        LOGGER.info("Concurrent search test completed:");
        LOGGER.info("  Successful searches: " + successCount.get());
        LOGGER.info("  Failed searches: " + errorCount.get());

        if (!exceptions.isEmpty()) {
            LOGGER.severe("Exceptions encountered: " + exceptions.size());
            exceptions.forEach(e -> LOGGER.severe("  " + e.getMessage()));
        }

        // Assertions
        assertEquals("All searches should succeed", NUM_THREADS * SEARCHES_PER_THREAD, successCount.get());
        assertEquals("No searches should fail", 0, errorCount.get());
        assertTrue("No exceptions should occur", exceptions.isEmpty());

        LOGGER.info("Thread safety verified successfully");
        LOGGER.info("****************************************************");
    }
}
