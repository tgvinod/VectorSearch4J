package com.vectorsearch.faiss.utils;

import java.util.Random;

import com.vectorsearch.faiss.swig.floatArray;
import com.vectorsearch.faiss.swig.intArray;
import com.vectorsearch.faiss.swig.longArray;

/**
 * Utility class for working with Faiss indices and SWIG-generated array types.
 * <p>
 * This class provides helper methods for converting between Java arrays and SWIG C-style arrays,
 * displaying arrays in a readable format, and generating test data. These utilities simplify
 * working with the JFaiss native interface.
 * </p>
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * // Convert Java 2D array to SWIG floatArray
 * float[][] vectors = {{1.0f, 2.0f}, {3.0f, 4.0f}};
 * floatArray faissArray = IndexHelper.makeFloatArray(vectors);
 *
 * // Convert SWIG array back to Java array
 * long[] javaArray = IndexHelper.toArray(swigArray, length);
 *
 * // Display search results in readable format
 * String output = IndexHelper.show(distances, numQueries, k);
 * }</pre>
 *
 * @since 1.0.0
 */
public class IndexHelper {
    
    /**
     * Formats a long array as a readable string with rows and columns.
     * <p>
     * Each row is labeled with its index and values are displayed in a tabular format.
     * Useful for displaying search result indices.
     * </p>
     *
     * @param a the SWIG long array to display
     * @param rows number of rows to display
     * @param cols number of columns per row
     * @return formatted string representation of the array
     */
    public static String show(longArray a, int rows, int cols) {

        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            sb.append(i).append('\t').append('|');
            for (int j = 0; j < cols; j++) {
                sb.append(String.format("%5d ", a.getitem(i * cols + j)));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    /**
     * Formats a float array as a readable string with rows and columns.
     * <p>
     * Each row is labeled with its index and values are displayed in a tabular format.
     * Useful for displaying search result distances.
     * </p>
     *
     * @param a the SWIG float array to display
     * @param rows number of rows to display
     * @param cols number of columns per row
     * @return formatted string representation of the array
     */
    public static String show(floatArray a, int rows, int cols) {
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            sb.append(i).append('\t').append('|');
            for (int j = 0; j < cols; j++) {
                sb.append(String.format("%7g ", a.getitem(i * cols + j)));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    /**
     * Converts a 2D Java float array to a SWIG floatArray.
     * <p>
     * The input vectors are flattened in row-major order. This is commonly used to
     * prepare vector data for adding to a Faiss index.
     * </p>
     *
     * @param vectors 2D array of vectors where each row is a vector
     * @return SWIG floatArray containing the flattened vector data
     * @throws ArrayIndexOutOfBoundsException if vectors array is empty
     */
    public static floatArray makeFloatArray(float[][] vectors) {
        final int d = vectors[0].length;
        final int nb = vectors.length;
        final floatArray fa = new floatArray(d * nb);
        for (int i = 0; i < nb; i++) {
            for (int j = 0; j < d; j++) {
                fa.setitem(d * i + j, vectors[i][j]);
            }
        }
        return fa;
    }

    /**
     * Converts a Java int array to a SWIG longArray.
     *
     * @param ints the Java int array to convert
     * @return SWIG longArray with the same values
     */
    public static longArray makeLongArray(int[] ints) {
        final int len = ints.length;
        final longArray la = new longArray(len);
        for (int i = 0; i < len; i++) {
            la.setitem(i, ints[i]);
        }
        return la;
    }

    /**
     * Converts a SWIG longArray to a Java long array.
     *
     * @param c_array the SWIG long array to convert
     * @param length number of elements to convert
     * @return Java long array with the converted values
     */
    public static long[] toArray(longArray c_array, int length) {
        return toArray(c_array, 0, length);
    }

    /**
     * Converts a portion of a SWIG longArray to a Java long array.
     *
     * @param c_array the SWIG long array to convert
     * @param start starting index (inclusive)
     * @param length total length of the output array
     * @return Java long array with the converted values
     */
    public static long[] toArray(longArray c_array, int start, int length) {
        final long[] re = new long[length];
        for (int i = start; i < length; i++) {
            re[i] = c_array.getitem(i);
        }
        return re;
    }

    /**
     * Converts a SWIG intArray to a Java int array.
     *
     * @param c_array the SWIG int array to convert
     * @param length number of elements to convert
     * @return Java int array with the converted values
     */
    public static int[] toArray(intArray c_array, int length) {
        return toArray(c_array, 0, length);
    }

    /**
     * Converts a portion of a SWIG intArray to a Java int array.
     *
     * @param c_array the SWIG int array to convert
     * @param start starting index (inclusive)
     * @param length total length of the output array
     * @return Java int array with the converted values
     */
    public static int[] toArray(intArray c_array, int start, int length) {
        final int[] re = new int[length];
        for (int i = start; i < length; i++) {
            re[i] = c_array.getitem(i);
        }
        return re;
    }

    /**
     * Converts a SWIG floatArray to a Java float array.
     *
     * @param c_array the SWIG float array to convert
     * @param length number of elements to convert
     * @return Java float array with the converted values
     */
    public static float[] toArray(floatArray c_array, int length) {
        return toArray(c_array, 0, length);
    }

    /**
     * Converts a portion of a SWIG floatArray to a Java float array.
     *
     * @param c_array the SWIG float array to convert
     * @param start starting index (inclusive)
     * @param length total length of the output array
     * @return Java float array with the converted values
     */
    public static float[] toArray(floatArray c_array, int start, int length) {
        final float[] re = new float[length];
        for (int i = start; i < length; i++) {
            re[i] = c_array.getitem(i);
        }
        return re;
    }

    /**
     * Generates a SWIG floatArray filled with random values for testing.
     * <p>
     * Each vector is filled with random float values between 0.0 and 1.0.
     * The first element of each vector is slightly modified to ensure uniqueness.
     * </p>
     *
     * @param size number of vectors to generate
     * @param dim dimension of each vector
     * @param random Random instance for generating values
     * @return SWIG floatArray containing random test data
     */
    public static floatArray makeRandomFloatArray(int size, int dim, Random random) {
        final floatArray array = new floatArray(size * dim);
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < dim; j++) {
                array.setitem(i * dim + j, random.nextFloat());
            }
            array.setitem(i * dim, i / 1000.f + array.getitem(i * dim));
        }
        return array;
    }
}