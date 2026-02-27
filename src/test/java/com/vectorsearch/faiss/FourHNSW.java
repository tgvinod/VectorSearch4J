package com.vectorsearch.faiss;

import java.util.logging.Logger;

import org.junit.Test;

import com.vectorsearch.faiss.swig.IndexHNSWFlat;
import com.vectorsearch.faiss.swig.floatArray;
import com.vectorsearch.faiss.swig.longArray;
import static com.vectorsearch.faiss.utils.IndexHelper.makeRandomFloatArray;
import static com.vectorsearch.faiss.utils.IndexHelper.show;


public class FourHNSW extends FaissTestCase {
    private static final Logger LOGGER = Logger.getLogger(FourHNSW.class.getName());
    private static final int dimension = 64;         // dimension of the vector
    private static final int inputRowCount = 10000;  // no of input vectors
    private static final int queryRowCount = 1000;   // no of query vectors

    private final floatArray inputVectors;
    private final floatArray queryVectors;
    private final IndexHNSWFlat index;

    public FourHNSW() {
        inputVectors = makeRandomFloatArray(inputRowCount, dimension, random);
        queryVectors = makeRandomFloatArray(queryRowCount, dimension, random);
        // M = 32: number of connections per layer
        index = new IndexHNSWFlat(dimension, 32);
    }

    @Override
    public void train() {
        index.add(inputRowCount, inputVectors.cast());
        final boolean isTrained = index.getIs_trained();
        final int nTotal = index.getNtotal();
        final String msg = "HNSW - isTrained = " + isTrained + ", nTotal = " + nTotal;
        LOGGER.info(msg);
    }

    @Override
    public void search() {
        final int rn = 4;
        final floatArray distances = new floatArray(queryRowCount * rn);
        final longArray indices = new longArray(queryRowCount * rn);
        index.search(queryRowCount, queryVectors.cast(), rn, distances.cast(), indices.cast());
        LOGGER.info("HNSW Search Results (first 5 queries):");
        LOGGER.info(show(distances, 5, rn));
        LOGGER.info(show(indices, 5, rn));
    }

    @Test
    public void hnswTest() {
        final FourHNSW fourHNSW = new FourHNSW();
        LOGGER.info("****************************************************");
        LOGGER.info("Training HNSW index...");
        fourHNSW.train();
        LOGGER.info("Searching HNSW index...");
        fourHNSW.search();
        LOGGER.info("****************************************************");
        assert true;
    }
}
