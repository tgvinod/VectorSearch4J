# VectorSearch4J

**Modern Java bindings for Facebook's Faiss library** - Production-ready vector similarity search with enhanced features, comprehensive testing, and professional documentation.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java 11+](https://img.shields.io/badge/Java-11%2B-blue.svg)](https://openjdk.java.net/)
[![Version](https://img.shields.io/badge/version-2.0.0-green.svg)](https://github.com/gdbsuel/VectorSearch4J)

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
   - High-level API layer (planned)

---

## 🚀 **Quick Start**

### **Adding to Your Project**

```xml
<dependency>
  <groupId>com.gdbsuel</groupId>
  <artifactId>VectorSearch4J</artifactId>
  <version>2.0.0</version>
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
- ✅ Add vectors to index
- ✅ Search for k-nearest neighbors
- ✅ Range search
- ✅ Save/load indices to/from disk
- ✅ Index statistics and metadata
- ✅ Concurrent search operations (thread-safe)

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
git clone https://github.com/gdbsuel/VectorSearch4J.git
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

- **OneFlat**: Basic IndexFlatL2 operations
- **TwoIVFFlat**: Inverted file index with clustering
- **ThreeIVFPQ**: Product quantization index
- **FourHNSW**: HNSW graph-based index
- **FiveIndexIO**: Index serialization/deserialization
- **IndexHelperTest**: Utility method validation
- **SixConcurrentSearch**: Thread safety and concurrent operations

Run all tests:
```bash
mvn test -Dtest=FaissTestRunner
```

---

## 🗺️ **Roadmap**

### **Phase 1: Foundation** ✅ (Completed - v2.0.0)
- [x] Java 11 upgrade
- [x] Updated dependencies and security patches
- [x] 2x expanded test coverage
- [x] Comprehensive JavaDoc documentation
- [x] Code quality improvements

### **Phase 2: Enhanced Features** (Planned - v2.1.0)
- [ ] Error handling with custom exceptions
- [ ] Input validation and better error messages
- [ ] SLF4J logging integration
- [ ] Code quality tools (SpotBugs, Checkstyle)

### **Phase 3: Advanced Capabilities** (Planned - v3.0.0)
- [ ] Cross-platform support (macOS, Windows)
- [ ] High-level fluent API layer
- [ ] Async search operations
- [ ] Resource lifecycle management (AutoCloseable)
- [ ] Metrics and observability

### **Phase 4: Enterprise Features** (Future)
- [ ] GPU support
- [ ] Connection pooling
- [ ] Batch processing utilities
- [ ] Spring Boot integration
- [ ] Cloud-native features

### **Enhancements by gdbsuel**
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

