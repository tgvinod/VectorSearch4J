/**
 * LangChain4j adapter for VectorSearch4J.
 *
 * <p>Provides {@link com.vectorsearch.faiss.langchain4j.FaissEmbeddingStore}, an
 * implementation of the LangChain4j {@code EmbeddingStore<TextSegment>} interface
 * backed by a {@link com.vectorsearch.faiss.store.FaissVectorStore}.
 *
 * <p>Requires {@code dev.langchain4j:langchain4j-core} on the runtime classpath.
 * Declare it as a {@code provided} or {@code optional} dependency in your build.
 *
 * @since 2.1.0
 */
package com.vectorsearch.faiss.langchain4j;
