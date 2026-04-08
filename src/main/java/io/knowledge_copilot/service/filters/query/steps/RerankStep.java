package io.knowledge_copilot.service.filters.query.steps;

import io.knowledge_copilot.data.mapper.RerankResponseMapper;
import io.knowledge_copilot.service.RerankService;
import io.knowledge_copilot.service.filters.query.context.MetadataKind;
import io.knowledge_copilot.service.filters.query.context.QueryContext;
import io.knowledge_copilot.service.filters.query.context.QueryTransformation;
import io.knowledge_copilot.service.filters.query.context.QueryTransformationType;
import io.knowledge_copilot.service.filters.query.context.calculator.RetrievalScoreCalculatorService;
import io.knowledge_copilot.service.filters.query.context.retrieved.RetrievedChunkMetadata;
import io.knowledge_copilot.service.filters.query.steps.support.QueryStepExecutor;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
@ConditionalOnProperty(
        prefix = "rag.pipeline.rerank",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
@RequiredArgsConstructor
public class RerankStep implements QueryPipelineStep {
    private final RerankService rerankService;
    private final RerankResponseMapper rerankResponseMapper;
    private final RetrievalScoreCalculatorService retrievalScoreCalculatorService;
    private final ObservationRegistry observationRegistry;

    //todo circuit breaker + avoid bad calls
    @Override
    public Mono<QueryContext> apply(QueryContext queryContext) {
        if (queryContext.getChunks() == null || queryContext.getChunks().isEmpty()) {
            retrievalScoreCalculatorService.finalizeScores(queryContext);
            return Mono.just(queryContext);
        }

        return rerankService
                .rerank(queryContext.getLatestValue(), queryContext.getChunks(), queryContext.getBm25Chunks())
                .mapNotNull(rerankResponse ->
                        Observation.createNotStarted(stepName(), observationRegistry)
                                .observe(() ->
                                        QueryStepExecutor.measure(queryContext, stepName(), () -> {
                                            var rerankedChunks = rerankResponseMapper.toChunks(rerankResponse);
                                            queryContext.addTransformation(
                                                    new QueryTransformation(
                                                            QueryTransformationType.RERANK_BASED,
                                                            queryContext.getLatestValue(),
                                                            Map.of(
                                                                    MetadataKind.RERANK, rerankedChunks,
                                                                    MetadataKind.RERANK_ENGINE, rerankResponse.model())));

                                            queryContext.getRerankedChunks().addAll(rerankedChunks);

                                            rerankedChunks.forEach(chunk -> {
                                                RetrievedChunkMetadata metadata = queryContext.getOrCreateChunk(
                                                        chunk.fileChunkId(),
                                                        chunk.filename(),
                                                        chunk.text());
                                                metadata.setRerankScore(chunk.score());
                                                metadata.setReranked(true);
                                            });

                                            retrievalScoreCalculatorService.finalizeScores(queryContext);
                                            return queryContext;
                                        })
                                )
                );
    }

    @Override
    public String stepName() {
        return "rerank";
    }
}
