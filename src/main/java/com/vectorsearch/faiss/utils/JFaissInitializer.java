package com.vectorsearch.faiss.utils;

import java.io.IOException;

import com.nativeutils.NativeUtils;

/**
 * Initializer class for loading the native Faiss library.
 * <p>
 * This class handles the one-time initialization of the JFaiss native library
 * by extracting and loading the SWIG-generated shared library from the JAR.
 * The initialization is thread-safe and idempotent - calling {@link #initialize()}
 * multiple times is safe and will only load the library once.
 * </p>
 *
 * <p>Usage:</p>
 * <pre>{@code
 * // Initialize before using any Faiss functionality
 * JFaissInitializer.initialize();
 *
 * // Now you can create and use Faiss indices
 * IndexFlatL2 index = new IndexFlatL2(dimension);
 * }</pre>
 *
 * <p><strong>Thread Safety:</strong> This class uses volatile boolean flag
 * and is safe to call from multiple threads concurrently.</p>
 *
 * @since 1.0.0
 */
public class JFaissInitializer {

    private static volatile boolean initialized = false;

    /**
     * Initializes the JFaiss native library by loading it from the JAR.
     * <p>
     * This method extracts the native library file from the JAR resources and
     * loads it into the JVM. It should be called once before using any Faiss
     * functionality. Subsequent calls are safe and will be ignored.
     * </p>
     *
     * <p><strong>Thread Safety:</strong> Multiple threads can safely call this
     * method concurrently. Only the first call will perform the actual initialization.</p>
     *
     * @throws IOException if the native library cannot be loaded or extracted
     */
    public static void initialize() throws IOException {
        if (!initialized) {
            initialized = true;
            NativeUtils.loadLibraryFromJar(JFaissConstants.SWIGFAISS_SO_FILE);
        }
    }
}
