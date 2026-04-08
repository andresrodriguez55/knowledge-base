package io.knowledge_copilot.service.filters.query.enrichment.steps;

import org.springframework.ai.document.Document;

public interface QueryEnrichment {
    Document enrich(Document document);
}
