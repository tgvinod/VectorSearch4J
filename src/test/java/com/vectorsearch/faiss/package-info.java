/**
 * Test suite for JFaiss library functionality.
 * <p>
 * This package contains comprehensive tests covering various aspects of the JFaiss library:
 * </p>
 *
 * <ul>
 *   <li>Different index types (Flat, IVF, IVFPQ, HNSW)</li>
 *   <li>Index persistence (save/load operations)</li>
 *   <li>Utility function correctness</li>
 *   <li>Thread safety and concurrent operations</li>
 * </ul>
 *
 * <h2>Test Classes</h2>
 * <dl>
 *   <dt>{@link com.vectorsearch.faiss.OneFlat}</dt>
 *   <dd>Tests IndexFlatL2 basic operations</dd>
 *
 *   <dt>{@link com.vectorsearch.faiss.TwoIVFFlat}</dt>
 *   <dd>Tests IndexIVFFlat with clustering</dd>
 *
 *   <dt>{@link com.vectorsearch.faiss.ThreeIVFPQ}</dt>
 *   <dd>Tests IndexIVFPQ with product quantization</dd>
 *
 *   <dt>{@link com.vectorsearch.faiss.FourHNSW}</dt>
 *   <dd>Tests HNSW graph-based index</dd>
 *
 *   <dt>{@link com.vectorsearch.faiss.FiveIndexIO}</dt>
 *   <dd>Tests index serialization and deserialization</dd>
 *
 *   <dt>{@link com.vectorsearch.faiss.IndexHelperTest}</dt>
 *   <dd>Tests utility methods for array conversions</dd>
 *
 *   <dt>{@link com.vectorsearch.faiss.SixConcurrentSearch}</dt>
 *   <dd>Tests thread safety of concurrent search operations</dd>
 * </dl>
 *
 * @since 1.0.0
 */
package com.vectorsearch.faiss;
