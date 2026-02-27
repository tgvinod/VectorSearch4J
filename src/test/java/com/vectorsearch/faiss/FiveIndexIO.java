package com.vectorsearch.faiss;

import java.io.File;
import java.io.IOException;
import java.util.logging.Logger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

import com.vectorsearch.faiss.swig.Index;
import com.vectorsearch.faiss.swig.IndexFlatL2;
import com.vectorsearch.faiss.swig.floatArray;
import com.vectorsearch.faiss.swig.longArray;
import com.vectorsearch.faiss.swig.swigfaiss;
import static com.vectorsearch.faiss.utils.IndexHelper.makeRandomFloatArray;
import static com.vectorsearch.faiss.utils.IndexHelper.show;


public class FiveIndexIO extends FaissTestCase {
    private static final Logger LOGGER = Logger.getLogger(FiveIndexIO.class.getName());
    private static final int dimension = 64;
    private static final int inputRowCount = 1000;
    private static final int queryRowCount = 10;
    private static final String INDEX_FILE = "test_index.faiss";

    @Override
    public void train() {
        // Not used in this test
    }

    @Override
    public void search() {
        // Not used in this test
    }

    @Test
    public void indexIOTest() throws IOException {
        LOGGER.info("****************************************************");
        LOGGER.info("Testing Index Save/Load operations...");

        floatArray inputVectors = makeRandomFloatArray(inputRowCount, dimension, random);
        IndexFlatL2 originalIndex = new IndexFlatL2(dimension);
        originalIndex.add(inputRowCount, inputVectors.cast());

        int originalTotal = originalIndex.getNtotal();
        LOGGER.info("Original index has " + originalTotal + " vectors");

        LOGGER.info("Saving index to file: " + INDEX_FILE);
        swigfaiss.write_index(originalIndex, INDEX_FILE);

        File indexFile = new File(INDEX_FILE);
        assertTrue("Index file should exist", indexFile.exists());
        assertTrue("Index file should not be empty", indexFile.length() > 0);
        LOGGER.info("Index saved successfully, file size: " + indexFile.length() + " bytes");

        LOGGER.info("Loading index from file...");
        Index loadedIndex = swigfaiss.read_index(INDEX_FILE);
        assertNotNull("Loaded index should not be null", loadedIndex);

        int loadedTotal = loadedIndex.getNtotal();
        LOGGER.info("Loaded index has " + loadedTotal + " vectors");
        assertEquals("Loaded index should have same number of vectors", originalTotal, loadedTotal);

        floatArray queryVectors = makeRandomFloatArray(queryRowCount, dimension, random);
        final int k = 4;
        floatArray distances = new floatArray(queryRowCount * k);
        longArray indices = new longArray(queryRowCount * k);

        loadedIndex.search(queryRowCount, queryVectors.cast(), k, distances.cast(), indices.cast());
        LOGGER.info("Search results from loaded index:");
        LOGGER.info(show(distances, 3, k));
        LOGGER.info(show(indices, 3, k));

        if (indexFile.exists()) {
            boolean deleted = indexFile.delete();
            LOGGER.info("Test index file deleted: " + deleted);
        }

        LOGGER.info("Index I/O test completed successfully");
        LOGGER.info("****************************************************");
    }
}
