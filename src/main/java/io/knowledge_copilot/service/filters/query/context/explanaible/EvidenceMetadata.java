package io.knowledge_copilot.service.filters.query.context.explanaible;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvidenceMetadata {
    private Integer totalRetrievedChunks;
    private Integer usedChunks;
    private Integer bm25Hits;
    private Integer vectorHits;
    private Integer rerankedHits;
    private Double coverage;
}
