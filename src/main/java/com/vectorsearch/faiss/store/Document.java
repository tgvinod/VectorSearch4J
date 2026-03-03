package com.vectorsearch.faiss.store;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a document stored in the vector store.
 *
 * <p>A Document combines a unique string identifier, a float vector embedding,
 * optional text content, and a {@link DocumentMetadata} bag for filtering.
 *
 * <pre>{@code
 * Document doc = Document.builder()
 *     .id("doc-42")
 *     .embedding(new float[]{0.1f, 0.2f, 0.3f})
 *     .content("Hello, world")
 *     .metadata("source", "web")
 *     .metadata("year", 2024)
 *     .build();
 * }</pre>
 *
 * @since 2.1.0
 */
public final class Document {

    private final String id;
    private final float[] embedding;
    private final String content;
    private final DocumentMetadata metadata;

    private Document(Builder builder) {
        this.id = builder.id != null ? builder.id : UUID.randomUUID().toString();
        this.embedding = Objects.requireNonNull(builder.embedding, "embedding must not be null");
        this.content = builder.content;
        DocumentMetadata base = builder.metadata != null ? builder.metadata : DocumentMetadata.empty();
        if (!builder.metadataEntries.isEmpty()) {
            Map<String, Object> merged = new LinkedHashMap<>(base.toMap());
            merged.putAll(builder.metadataEntries);
            this.metadata = DocumentMetadata.of(merged);
        } else {
            this.metadata = base;
        }
    }

    /** Returns the unique identifier for this document. Never null. */
    public String getId() { return id; }

    /** Returns the vector embedding. Never null. */
    public float[] getEmbedding() { return embedding; }

    /** Returns the text content, or {@code null} if not set. */
    public String getContent() { return content; }

    /** Returns the metadata. Never null. */
    public DocumentMetadata getMetadata() { return metadata; }

    /** Creates a new builder. */
    public static Builder builder() { return new Builder(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Document)) return false;
        return Objects.equals(id, ((Document) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Document{id='" + id + "', content='" + content + "', metadata=" + metadata + "}";
    }

    /** Fluent builder for {@link Document}. */
    public static final class Builder {
        private String id;
        private float[] embedding;
        private String content;
        private DocumentMetadata metadata;
        private final LinkedHashMap<String, Object> metadataEntries = new LinkedHashMap<>();

        private Builder() {}

        /** Sets the document ID. Defaults to a random UUID if not called. */
        public Builder id(String id) { this.id = id; return this; }

        /** Sets the embedding vector (required). */
        public Builder embedding(float[] embedding) { this.embedding = embedding; return this; }

        /** Sets the text content. */
        public Builder content(String content) { this.content = content; return this; }

        /** Sets metadata from an existing {@link DocumentMetadata}. */
        public Builder metadata(DocumentMetadata metadata) { this.metadata = metadata; return this; }

        /** Adds a single metadata key-value pair. */
        public Builder metadata(String key, Object value) {
            this.metadataEntries.put(key, value);
            return this;
        }

        /** Builds the {@link Document}. Throws {@link NullPointerException} if embedding is null. */
        public Document build() { return new Document(this); }
    }
}
