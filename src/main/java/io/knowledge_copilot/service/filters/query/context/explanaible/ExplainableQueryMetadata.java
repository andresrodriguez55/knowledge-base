package io.knowledge_copilot.service.filters.query.context.explanaible;

import io.knowledge_copilot.service.filters.query.context.*;
import io.knowledge_copilot.service.filters.query.context.retrieved.RetrievedChunkMetadata;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExplainableQueryMetadata {
    @Builder.Default
    private List<QueryTransformationView> queryEvolution = new ArrayList<>();

    @Builder.Default
    private List<RetrievedChunkMetadata> retrievedChunks = new ArrayList<>();

    private ConfidenceMetadata confidence;
    private EvidenceMetadata evidence;
    private SystemInsightsMetadata systemInsights;

    @Builder.Default
    private List<PipelineStepMetric> timings = new ArrayList<>();
}
