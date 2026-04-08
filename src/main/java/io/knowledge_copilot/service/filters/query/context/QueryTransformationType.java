package io.knowledge_copilot.service.filters.query.context;

public enum QueryTransformationType {
    ORIGINAL,
    ENRICHED,
    KEYWORD_BASED,
    BM25,
    TAG_BASED,
    CHUNK_BASED,
    RERANK_BASED,
    FINAL
}