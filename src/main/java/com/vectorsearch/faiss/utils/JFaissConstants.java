package com.vectorsearch.faiss.utils;

import java.util.Collections;
import java.util.List;

/**
 * Constants used throughout the JFaiss library.
 * <p>
 * This class defines configuration constants such as supported operating systems
 * and native library file paths.
 * </p>
 *
 * @since 1.0.0
 */
public class JFaissConstants {
    
    /**
     * List of operating systems supported by JFaiss-CPU.
     * Currently only Linux is supported for CPU-only builds.
     */
    public static final List<String> SUPPORTED_OS = Collections.singletonList("Linux");
    
    /**
     * Path to the SWIG-generated native library file within the JAR resources.
     * This shared library contains the compiled Faiss C++ code and JNI bindings.
     */
    public static final String SWIGFAISS_SO_FILE = "/_swigfaiss.so";
}
