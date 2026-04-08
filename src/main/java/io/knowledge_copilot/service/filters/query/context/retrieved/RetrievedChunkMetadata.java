package io.knowledge_copilot.service.filters.query.context.retrieved;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetrievedChunkMetadata {
    private Long fileChunkId;

    private String filename;
    private String text;

    private Double bm25Score;
    private Double vectorScore;
    private Double rerankScore;
    private Double finalScore;

    private boolean selectedForAnswer;
    private String selectionReason;
    private CitationScoreLevel scoreLevel;

    @Builder.Default
    private boolean retrievedByBm25 = false;

    @Builder.Default
    private boolean retrievedByVector = false;

    @Builder.Default
    private boolean reranked = false;
}
