package io.knowledge_copilot.service.filters.query.enrichment;

import io.knowledge_copilot.service.filters.query.enrichment.steps.QueryEnrichment;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class QueryEnrichmentProcessor {
    private final List<QueryEnrichment> queryEnrichmentList;

    //todo use the bulkhead + priority also here
    public Document enrich(Document document) {
        for (QueryEnrichment queryEnrichment : queryEnrichmentList) {
            document = queryEnrichment.enrich(document);
        }
        return document;
    }
}
