package io.knowledge_copilot.service.filters.chunk;

import org.springframework.ai.document.Document;

public interface ChunkEnrichment {
    Document enrich(Document document);
}
