package com.vectorsearch.faiss;

import java.util.Random;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import org.junit.Test;

import com.vectorsearch.faiss.swig.floatArray;
import com.vectorsearch.faiss.swig.intArray;
import com.vectorsearch.faiss.swig.longArray;
import com.vectorsearch.faiss.utils.IndexHelper;

/**
 * Test case for IndexHelper utility methods.
 * Tests array conversions, formatting, and data manipulation functions.
 */
public class IndexHelperTest extends FaissTestCase {

    @Override
    public void train() {
        // Not used in this test
    }

    @Override
    public void search() {
        // Not used in this test
    }

    @Test
    public void testMakeFloatArrayFromJavaArray() {
        float[][] vectors = {
            {1.0f, 2.0f, 3.0f},
            {4.0f, 5.0f, 6.0f},
            {7.0f, 8.0f, 9.0f}
        };

        floatArray result = IndexHelper.makeFloatArray(vectors);
        assertNotNull("Result should not be null", result);

        // Verify values
        assertEquals(1.0f, result.getitem(0), 0.001f);
        assertEquals(2.0f, result.getitem(1), 0.001f);
        assertEquals(3.0f, result.getitem(2), 0.001f);
        assertEquals(4.0f, result.getitem(3), 0.001f);
        assertEquals(9.0f, result.getitem(8), 0.001f);
    }

    @Test
    public void testMakeLongArray() {
        int[] ints = {1, 2, 3, 4, 5};
        longArray result = IndexHelper.makeLongArray(ints);
        assertNotNull("Result should not be null", result);

        // Verify values
        for (int i = 0; i < ints.length; i++) {
            assertEquals(ints[i], result.getitem(i));
        }
    }

    @Test
    public void testLongArrayToJavaArray() {
        longArray cArray = new longArray(5);
        for (int i = 0; i < 5; i++) {
            cArray.setitem(i, i * 10);
        }

        long[] result = IndexHelper.toArray(cArray, 5);
        assertNotNull("Result should not be null", result);
        assertEquals(5, result.length);

        long[] expected = {0, 10, 20, 30, 40};
        assertArrayEquals(expected, result);
    }

    @Test
    public void testIntArrayToJavaArray() {
        intArray cArray = new intArray(4);
        cArray.setitem(0, 100);
        cArray.setitem(1, 200);
        cArray.setitem(2, 300);
        cArray.setitem(3, 400);

        int[] result = IndexHelper.toArray(cArray, 4);
        assertNotNull("Result should not be null", result);
        assertEquals(4, result.length);

        int[] expected = {100, 200, 300, 400};
        assertArrayEquals(expected, result);
    }

    @Test
    public void testFloatArrayToJavaArray() {
        floatArray cArray = new floatArray(3);
        cArray.setitem(0, 1.5f);
        cArray.setitem(1, 2.5f);
        cArray.setitem(2, 3.5f);

        float[] result = IndexHelper.toArray(cArray, 3);
        assertNotNull("Result should not be null", result);
        assertEquals(3, result.length);

        float[] expected = {1.5f, 2.5f, 3.5f};
        assertArrayEquals(expected, result, 0.001f);
    }

    @Test
    public void testMakeRandomFloatArray() {
        int size = 10;
        int dim = 4;
        Random testRandom = new Random(123);

        floatArray result = IndexHelper.makeRandomFloatArray(size, dim, testRandom);
        assertNotNull("Result should not be null", result);

        // Verify all values are valid floats
        for (int i = 0; i < size * dim; i++) {
            float value = result.getitem(i);
            assertNotNull("Value should not be null", value);
        }
    }

    @Test
    public void testShowLongArray() {
        longArray arr = new longArray(12);
        for (int i = 0; i < 12; i++) {
            arr.setitem(i, i);
        }

        String result = IndexHelper.show(arr, 3, 4);
        assertNotNull("Result should not be null", result);
        // Result should contain formatted output with rows and columns
        assert result.contains("0\t|");
        assert result.contains("1\t|");
        assert result.contains("2\t|");
    }

    @Test
    public void testShowFloatArray() {
        floatArray arr = new floatArray(6);
        arr.setitem(0, 1.1f);
        arr.setitem(1, 2.2f);
        arr.setitem(2, 3.3f);
        arr.setitem(3, 4.4f);
        arr.setitem(4, 5.5f);
        arr.setitem(5, 6.6f);

        String result = IndexHelper.show(arr, 2, 3);
        assertNotNull("Result should not be null", result);
        // Result should contain formatted output
        assert result.contains("0\t|");
        assert result.contains("1\t|");
    }

    @Test
    public void testEmptyArrayConversion() {
        int[] emptyInts = {};
        longArray result = IndexHelper.makeLongArray(emptyInts);
        assertNotNull("Result should not be null even for empty array", result);
    }

    @Test
    public void testArrayToJavaArrayWithOffset() {
        longArray cArray = new longArray(10);
        for (int i = 0; i < 10; i++) {
            cArray.setitem(i, i);
        }

        long[] result = IndexHelper.toArray(cArray, 5, 10);
        assertEquals(10, result.length);
        assertEquals(5, result[5]);
        assertEquals(9, result[9]);
    }
}
