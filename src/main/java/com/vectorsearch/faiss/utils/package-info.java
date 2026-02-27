/**
 * Utility classes for working with JFaiss indices and native types.
 * <p>
 * This package provides helper classes that simplify common operations when
 * working with the JFaiss library, including:
 * </p>
 *
 * <ul>
 *   <li>Array conversion between Java and SWIG native types</li>
 *   <li>Library initialization and native library loading</li>
 *   <li>Constants and configuration values</li>
 *   <li>Formatting and display utilities</li>
 * </ul>
 *
 * <h2>Main Classes</h2>
 * <dl>
 *   <dt>{@link com.vectorsearch.faiss.utils.IndexHelper}</dt>
 *   <dd>Provides conversion methods between Java arrays and SWIG arrays,
 *       display utilities, and test data generation</dd>
 *
 *   <dt>{@link com.vectorsearch.faiss.utils.JFaissInitializer}</dt>
 *   <dd>Handles one-time initialization of the native Faiss library</dd>
 *
 *   <dt>{@link com.vectorsearch.faiss.utils.JFaissConstants}</dt>
 *   <dd>Defines library-wide constants and configuration values</dd>
 * </dl>
 *
 * @since 1.0.0
 */
package com.vectorsearch.faiss.utils;
