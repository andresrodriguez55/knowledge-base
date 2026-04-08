package io.knowledge_copilot.service.filters.query.steps;

import io.knowledge_copilot.config.ai.QueryProperties;
import io.knowledge_copilot.search.data.dto.GetAllBm25ResponseDto;
import io.knowledge_copilot.search.service.ChunkDocumentService;
import io.knowledge_copilot.service.filters.query.context.MetadataKind;
import io.knowledge_copilot.service.filters.query.context.QueryContext;
import io.knowledge_copilot.service.filters.query.context.QueryTransformation;
import io.knowledge_copilot.service.filters.query.context.QueryTransformationType;
import io.knowledge_copilot.service.filters.query.context.retrieved.RetrievedChunkMetadata;
import io.knowledge_copilot.service.filters.query.steps.support.QueryStepExecutor;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(
        prefix = "rag.pipeline.bm25-retrieval",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
@RequiredArgsConstructor
public class BM25RetrievalStep implements QueryPipelineStep {
    private final ChunkDocumentService chunkDocumentService;
    private final QueryProperties queryProperties;
    private final ObservationRegistry observationRegistry;

    @Override
    public Mono<QueryContext> apply(QueryContext queryContext) {
        return Mono.fromCallable(() -> Observation.createNotStarted(stepName(), observationRegistry)
                .observe(() ->
                        QueryStepExecutor.measure(queryContext, stepName(), () -> {
                            List<GetAllBm25ResponseDto> elasticResults = chunkDocumentService.search(
                                    queryContext.getLatestValue(),
                                    new ArrayList<>(queryContext.getUserContext().getLdapGroupNameSet()),
                                    queryProperties.getTopK());

                            queryContext.getBm25Chunks().addAll(elasticResults);

                            queryContext.addTransformation(
                                    new QueryTransformation(
                                            QueryTransformationType.BM25,
                                            queryContext.getLatestValue(),
                                            Map.of(MetadataKind.BM25, elasticResults)));

                            elasticResults.forEach(chunk -> {
                                RetrievedChunkMetadata metadata = queryContext.getOrCreateChunk(
                                        chunk.fileChunkId(),
                                        chunk.filename(),
                                        chunk.text());
                                metadata.setBm25Score(Double.valueOf(chunk.score()));
                                metadata.setRetrievedByBm25(true);
                            });

                            return queryContext;
                        })
                )
        ).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public String stepName() {
        return "bm25-retrieval";
    }
}
