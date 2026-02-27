/**
 * Core JFaiss library package containing SWIG-generated bindings for Faiss.
 * <p>
 * This package provides Java bindings to Facebook's Faiss library for efficient
 * similarity search and clustering of dense vectors. It includes various index types
 * optimized for different use cases and performance requirements.
 * </p>
 *
 * <h2>Key Features</h2>
 * <ul>
 *   <li>Multiple index types (Flat, IVF, HNSW, PQ, etc.)</li>
 *   <li>Support for L2 and inner product distance metrics</li>
 *   <li>Efficient nearest neighbor search</li>
 *   <li>Index persistence (save/load operations)</li>
 *   <li>CPU-optimized implementations</li>
 * </ul>
 *
 * <h2>Quick Start</h2>
 * <pre>{@code
 * // Initialize the library
 * JFaissInitializer.initialize();
 *
 * // Create an index
 * int dimension = 128;
 * IndexFlatL2 index = new IndexFlatL2(dimension);
 *
 * // Add vectors
 * floatArray vectors = IndexHelper.makeFloatArray(myVectors);
 * index.add(numVectors, vectors.cast());
 *
 * // Search
 * int k = 10;
 * floatArray distances = new floatArray(numQueries * k);
 * longArray indices = new longArray(numQueries * k);
 * index.search(numQueries, queryVectors.cast(), k, distances.cast(), indices.cast());
 * }</pre>
 *
 * @see com.vectorsearch.faiss.utils Package containing utility classes
 * @see <a href="https://github.com/facebookresearch/faiss">Faiss on GitHub</a>
 * @since 1.0.0
 */
package com.vectorsearch.faiss;
