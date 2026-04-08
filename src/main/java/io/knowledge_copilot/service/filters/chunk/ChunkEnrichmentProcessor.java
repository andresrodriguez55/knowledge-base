package io.knowledge_copilot.service.filters.chunk;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChunkEnrichmentProcessor {
    private final List<ChunkEnrichment> chunkEnrichmentList;

    //todo use the bulkhead + priority also here
    public Document enrich(Document document) {
        for (ChunkEnrichment chunkEnrichment : chunkEnrichmentList) {
            document = chunkEnrichment.enrich(document);
        }
        return document;
    }
}
