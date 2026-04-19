# VectorSearch4J

**Modern Java bindings for Facebook's Faiss library** - Production-ready vector similarity search with metadata filtering, LangChain4j and Spring AI adapters, comprehensive testing, and professional documentation.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java 11+](https://img.shields.io/badge/Java-11%2B-blue.svg)](https://openjdk.java.net/)
[![Version](https://img.shields.io/badge/version-2.1.0-green.svg)](https://github.com/tgvinod/VectorSearch4J)

---

## 🎯 **Goals & Purpose**

VectorSearch4J aims to provide a **robust, modern, and well-documented** Java interface to Faiss (Facebook AI Similarity Search) with the following objectives:

### **Primary Goals**

1. **🔧 Modern Java Ecosystem**
   - Java 11+ support with modern language features
   - Updated dependencies with security patches
   - Professional build tooling and practices

2. **✅ Production Readiness**
   - Comprehensive test coverage (2x+ expanded from original)
   - Thread safety verification
   - Index persistence testing
   - Real-world usage examples

3. **📚 Developer Experience**
   - Professional JavaDoc documentation for all public APIs
   - Clear package organization and structure
   - Intuitive utility methods for common operations
   - Helpful error messages and validation

4. **🚀 Performance & Scalability**
   - Leverage Faiss's highly optimized C++ implementation
   - Support for multiple index types (Flat, IVF, HNSW, PQ, etc.)
   - Efficient batch operations
   - Memory-efficient vector handling

5. **🌐 Future-Proof Architecture**
   - Foundation for GPU support
   - Extensible design for additional features
   - Cross-platform compatibility roadmap
   - High-level `VectorStore` / `Document` API with metadata filtering ✅
   - LangChain4j and Spring AI framework adapters ✅

---

## 🚀 **Quick Start**

### **Adding to Your Project**

```xml
<dependency>
  <groupId>com.gdbsuel</groupId>
  <artifactId>VectorSearch4J</artifactId>
  <version>2.1.0</version>
</dependency>
```

### **Basic Usage**

```java
import com.vectorsearch.faiss.swig.*;
import com.vectorsearch.faiss.utils.*;

// Initialize the library (once)
JFaissInitializer.initialize();

// Create an index
int dimension = 128;
IndexFlatL2 index = new IndexFlatL2(dimension);

// Prepare vectors
float[][] vectors = {
    {1.0f, 2.0f, ...},  // vector 1
    {3.0f, 4.0f, ...}   // vector 2
};
floatArray faissVectors = IndexHelper.makeFloatArray(vectors);

// Add vectors to index
index.add(vectors.length, faissVectors.cast());
System.out.println("Index contains " + index.getNtotal() + " vectors");

// Search
int k = 10;  // Find 10 nearest neighbors
floatArray queryVector = IndexHelper.makeFloatArray(new float[][]{{...}});
floatArray distances = new floatArray(k);
longArray indices = new longArray(k);

index.search(1, queryVector.cast(), k, distances.cast(), indices.cast());

// Display results
System.out.println(IndexHelper.show(distances, 1, k));
System.out.println(IndexHelper.show(indices, 1, k));
```

---

## 🗄️ **Vector Store & Metadata Filtering** *(v2.1.0)*

VectorSearch4J now ships a high-level document-centric API on top of raw Faiss, with first-class metadata filtering and framework adapters.

### **Core VectorStore API**

```java
// Build a store (flat L2, HNSW, or any custom Faiss index)
FaissVectorStore store = VectorStoreBuilder.flatL2(384);
// or:  VectorStoreBuilder.hnsw(384, 32)
// or:  FaissVectorStore.builder().dimension(384).oversamplingFactor(5).build()

// Add documents with metadata
store.add(Document.builder()
    .embedding(myEmbedding)
    .content("Attention is all you need")
    .metadata("source", "arxiv")
    .metadata("year", 2017)
    .metadata("tags", List.of("transformers", "nlp"))
    .build());

// Similarity search with metadata filter
List<SearchResult> results = store.search(SearchRequest.builder()
    .queryEmbedding(queryVec)
    .topK(5)
    .filter(MetadataFilter.and(
        MetadataFilter.eq("source", "arxiv"),
        MetadataFilter.gte("year", 2020)))
    .build());

results.forEach(r ->
    System.out.printf("score=%.4f  content=%s%n",
        r.getScore(), r.getDocument().getContent()));
```

### **Metadata Filter DSL**

| Method | Description |
|--------|-------------|
| `MetadataFilter.eq(key, value)` | Exact equality |
| `MetadataFilter.ne(key, value)` | Not equal |
| `MetadataFilter.gt/gte/lt/lte(key, value)` | Numeric comparisons |
| `MetadataFilter.in(key, collection)` | Value in set |
| `MetadataFilter.notIn(key, collection)` | Value not in set |
| `MetadataFilter.isNull/isNotNull(key)` | Null checks |
| `MetadataFilter.and(f1, f2, ...)` | Logical AND |
| `MetadataFilter.or(f1, f2, ...)` | Logical OR |
| `MetadataFilter.not(f)` | Negation |

Or use the fluent builder:

```java
MetadataFilter filter = MetadataFilterBuilder.newBuilder()
    .eq("source", "arxiv")
    .gte("year", 2022)
    .in("language", List.of("en", "fr"))
    .build();  // AND semantics by default; call .orMode() to switch
```

---

## 🔗 **LangChain4j Integration** *(v2.1.0)*

`FaissEmbeddingStore` implements LangChain4j's `EmbeddingStore<TextSegment>` — drop it into any LangChain4j pipeline:

```xml
<!-- Add langchain4j-core to your project -->
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-core</artifactId>
    <version>0.36.0</version>
</dependency>
```

```java
EmbeddingStore<TextSegment> store = FaissEmbeddingStore.builder()
    .dimension(384)
    .oversamplingFactor(4)
    .build();

// Works with any LangChain4j EmbeddingStoreIngestor or retriever
EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
    .embeddingModel(embeddingModel)
    .embeddingStore(store)
    .build();

ingestor.ingest(document);

// Search with LangChain4j native filter expressions
EmbeddingSearchResult<TextSegment> result = store.search(
    EmbeddingSearchRequest.builder()
        .queryEmbedding(queryEmbedding)
        .maxResults(5)
        .filter(new And(
            new IsEqualTo("source", "arxiv"),
            new IsGreaterThanOrEqualTo("year", 2022)))
        .build());
```

All LangChain4j filter types are supported: `IsEqualTo`, `IsNotEqualTo`, `IsGreaterThan`, `IsGreaterThanOrEqualTo`, `IsLessThan`, `IsLessThanOrEqualTo`, `IsIn`, `IsNotIn`, `And`, `Or`, `Not`.

---

## 🌿 **Spring AI Integration** *(v2.1.0)*

`FaissVectorStoreAdapter` implements Spring AI's `VectorStore` interface:

```xml
<!-- Add spring-ai-core to your project -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-core</artifactId>
    <version>1.0.0</version>
</dependency>
```

```java
@Bean
VectorStore vectorStore() {
    return FaissVectorStoreAdapter.builder()
        .dimension(384)
        .name("faiss-knowledge-base")
        .build();
}

// Direct vector search with Spring AI filter expressions
List<Document> docs = adapter.similaritySearch(
    queryEmbedding, 10, 0.7,
    new Filter(new Expression(ExpressionType.EQ,
        new Key("source"), new Value("arxiv"))));
```

Spring AI filter expression types supported: `EQ`, `NE`, `GT`, `GTE`, `LT`, `LTE`, `IN`, `NIN`, `AND`, `OR`, `NOT`.

---

## ✨ **Key Features**

### **Index Types Supported**
- **IndexFlatL2** / **IndexFlatIP** - Exact search (brute force)
- **IndexIVFFlat** - Inverted file with flat quantizer
- **IndexIVFPQ** - Inverted file with product quantization
- **IndexHNSW** - Hierarchical Navigable Small World graphs
- **IndexPQ** - Product quantization
- **IndexLSH** - Locality-sensitive hashing
- **And many more...**

### **Distance Metrics**
- L2 (Euclidean distance)
- Inner Product (IP)
- Cosine similarity (via normalization + IP)

### **Operations**
- ✅ Add vectors to index (single and batch)
- ✅ Search for k-nearest neighbors
- ✅ Metadata-filtered similarity search
- ✅ Range search
- ✅ Save/load indices to/from disk
- ✅ Document deletion by ID
- ✅ Index statistics and metadata
- ✅ Concurrent search operations (thread-safe)
- ✅ LangChain4j `EmbeddingStore<TextSegment>` interface
- ✅ Spring AI `VectorStore` interface

---

## 📋 **Requirements**

- **Java**: 11 or higher
- **OS**: Linux (CPU only version)
- **Dependencies**: Automatically managed by Maven
- **Build Tools**: Docker (for building from source) or Maven

---

## 🏗️ **Building from Source**

### **Using Docker** (Recommended)

```bash
git clone https://github.com/tgvinod/VectorSearch4J.git
cd VectorSearch4J
git submodule update --init
docker build -t vectorsearch4j-source .
```

### **Local Build** (Requires native Faiss installation)

```bash
mvn clean package
```

### **Running Tests**

```bash
mvn clean test
```

---

## 📖 **Documentation**

- **JavaDoc**: Generate with `mvn javadoc:javadoc` (output in `target/site/apidocs/`)
- **Examples**: See `src/test/java/com/vectorsearch/faiss/` for comprehensive examples
- **Faiss Documentation**: [https://github.com/facebookresearch/faiss/wiki](https://github.com/facebookresearch/faiss/wiki)

---

## 🧪 **Testing**

VectorSearch4J includes comprehensive test coverage:

**Low-level Faiss index tests** (Linux only — require native library):
- **OneFlat**: Basic IndexFlatL2 operations
- **TwoIVFFlat**: Inverted file index with clustering
- **ThreeIVFPQ**: Product quantization index
- **FourHNSW**: HNSW graph-based index
- **FiveIndexIO**: Index serialization/deserialization
- **SixConcurrentSearch**: Thread safety and concurrent operations
- **IndexHelperTest**: Utility method validation

**High-level VectorStore tests** (pure-Java unit tests run on all platforms):
- **MetadataFilterTest**: All filter predicates and `MetadataFilterBuilder`
- **FaissVectorStoreTest**: Add, batch-add, metadata filtering, delete, `VectorStoreBuilder`
- **FaissEmbeddingStoreTest**: LangChain4j adapter — ingest, search with filter expressions, remove
- **FaissVectorStoreAdapterTest**: Spring AI adapter — filter conversion, search, delete

Run all tests:
```bash
mvn test -Dtest=FaissTestRunner   # low-level Faiss tests (Linux)
mvn test -Dtest=MetadataFilterTest  # pure-Java filter tests (any platform)
mvn test                            # everything
```

---

## 🗺️ **Roadmap**

### **Phase 1: Foundation** ✅ (Completed - v2.0.0)
- [x] Java 11 upgrade
- [x] Updated dependencies and security patches
- [x] 2x expanded test coverage
- [x] Comprehensive JavaDoc documentation
- [x] Code quality improvements

### **Phase 2: Enhanced Features** ✅ (Completed - v2.1.0)
- [x] High-level `VectorStore` / `Document` / `DocumentMetadata` API
- [x] Metadata filter DSL (`MetadataFilter`, `MetadataFilterBuilder`)
- [x] LangChain4j `EmbeddingStore<TextSegment>` adapter
- [x] Spring AI `VectorStore` adapter
- [x] Filter serialization to/from plain maps (JSON-ready)
- [x] `VectorStoreBuilder` convenience factory (flatL2, flatIP, HNSW)
- [x] `AutoCloseable` resource lifecycle management

### **Phase 3: Advanced Capabilities** (Planned - v3.0.0)
- [ ] Cross-platform support (macOS, Windows)
- [ ] Async / virtual-thread search API (Java 21)
- [ ] Hybrid search (dense + sparse / BM25 fusion)
- [ ] OpenTelemetry observability spans
- [ ] Metrics and observability

### **Phase 4: Enterprise Features** (Future)
- [ ] GPU support
- [ ] INT8/INT4 quantized index builder
- [ ] Spring Boot auto-configuration starter
- [ ] GraalVM native-image support
- [ ] Cloud-native features

### **Enhancements by tgvinod**
- Java 11+ modernization
- Expanded test suite (HNSW, IndexIO, concurrency, utilities)
- Professional JavaDoc documentation
- Build system improvements
- Rebranding and enhanced project structure

### **Based On**
- **Facebook Faiss**: [https://github.com/facebookresearch/faiss](https://github.com/facebookresearch/faiss)
- **Original JFaiss-CPU**: [https://github.com/RamanRajarathinam/JFaiss-CPU](https://github.com/RamanRajarathinam/JFaiss-CPU)

---

## 📄 **License**

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.

The Faiss library itself is also under the MIT License.

