/**
 * High-level vector store abstractions built on top of Faiss.
 *
 * <p>This package provides a document-centric API for storing and retrieving
 * vectors with associated metadata. Key classes:
 * <ul>
 *   <li>{@link com.vectorsearch.faiss.store.Document} - a vector + content + metadata unit</li>
 *   <li>{@link com.vectorsearch.faiss.store.DocumentMetadata} - typed metadata container</li>
 *   <li>{@link com.vectorsearch.faiss.store.MetadataFilter} - predicate DSL for filtering</li>
 *   <li>{@link com.vectorsearch.faiss.store.VectorStore} - core interface</li>
 *   <li>{@link com.vectorsearch.faiss.store.FaissVectorStore} - Faiss-backed implementation</li>
 * </ul>
 *
 * @since 2.1.0
 */
package com.vectorsearch.faiss.store;
