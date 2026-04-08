package io.knowledge_copilot.service.filters.query.steps.config;

import io.knowledge_copilot.service.filters.query.steps.*;
import io.knowledge_copilot.service.filters.query.steps.composite.ParallelPipelineStep;
import io.knowledge_copilot.service.filters.query.steps.composite.SequentialPipelineStep;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Configuration
public class RagPipelineConfig {
    @Bean
    public QueryPipelineStep enterpriseRagPipeline(
            Optional<QueryEnrichmentStep> enrichmentStep,
            Optional<TagRetrievalStep> tagStep,
            Optional<KeywordExtractionStep> keywordStep,
            Optional<ChunkRetrievalStep> chunkStep,
            Optional<BM25RetrievalStep> bm25Step,
            Optional<RerankStep> rerankStep,
            ResponseBuilderStep responseStep) {
        List<QueryPipelineStep> mainFlow = new ArrayList<>();
        enrichmentStep.ifPresent(mainFlow::add);

        List<QueryPipelineStep> parallelRetrievals = new ArrayList<>();
        bm25Step.ifPresent(parallelRetrievals::add);
        chunkStep.ifPresent(chunk -> {
            List<QueryPipelineStep> densePreReqs = new ArrayList<>();
            tagStep.ifPresent(densePreReqs::add);
            keywordStep.ifPresent(densePreReqs::add);

            if (densePreReqs.isEmpty()) {
                parallelRetrievals.add(chunk);
            } else {
                parallelRetrievals.add(new SequentialPipelineStep(List.of(
                        new ParallelPipelineStep(densePreReqs),
                        chunk
                )));
            }
        });

        if (!parallelRetrievals.isEmpty()) {
            mainFlow.add(new ParallelPipelineStep(parallelRetrievals));
        }

        rerankStep.ifPresent(mainFlow::add);

        mainFlow.add(responseStep);

        return new SequentialPipelineStep(mainFlow);
    }
}