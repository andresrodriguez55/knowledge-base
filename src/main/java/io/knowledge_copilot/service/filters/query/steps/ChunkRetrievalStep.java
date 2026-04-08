package io.knowledge_copilot.service.filters.query.steps;

import io.knowledge_copilot.config.ai.QueryProperties;
import io.knowledge_copilot.data.dto.request.GetAllVectorChunkRequestDto;
import io.knowledge_copilot.data.dto.response.GetAllVectorChunkResponseDto;
import io.knowledge_copilot.service.VectorService;
import io.knowledge_copilot.service.filters.query.context.MetadataKind;
import io.knowledge_copilot.service.filters.query.context.QueryContext;
import io.knowledge_copilot.service.filters.query.context.QueryTransformation;
import io.knowledge_copilot.service.filters.query.context.QueryTransformationType;
import io.knowledge_copilot.service.filters.query.context.retrieved.RetrievedChunkMetadata;
import io.knowledge_copilot.service.filters.query.steps.support.QueryStepExecutor;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ChunkRetrievalStep implements QueryPipelineStep {
    private final VectorService vectorService;
    private final QueryProperties queryProperties;
    private final ObservationRegistry observationRegistry;

    @Override
    public Mono<QueryContext> apply(QueryContext queryContext) {
        return Mono.fromCallable(() -> Observation.createNotStarted(stepName(), observationRegistry)
                .observe(() ->
                        QueryStepExecutor.measure(queryContext, stepName(), () -> {
                            List<GetAllVectorChunkResponseDto> chunks =
                                    vectorService.findAllChunk(
                                            new GetAllVectorChunkRequestDto(
                                                    queryContext.getLatestValue(),
                                                    queryProperties.getTopK(),
                                                    queryProperties.getThreshold(),
                                                    queryContext.getUserContext().getLdapGroupNameSet(),
                                                    queryContext.getTags(),
                                                    queryContext.getKeywords()));

                            queryContext.getChunks().addAll(chunks);

                            queryContext.addTransformation(
                                    new QueryTransformation(
                                            QueryTransformationType.CHUNK_BASED,
                                            queryContext.getLatestValue(),
                                            Map.of(MetadataKind.CHUNKS, chunks)));

                            chunks.forEach(chunk -> {
                                RetrievedChunkMetadata metadata = queryContext.getOrCreateChunk(
                                        chunk.fileChunkId(),
                                        chunk.filename(),
                                        chunk.text());
                                metadata.setVectorScore(chunk.score());
                                metadata.setRetrievedByVector(true);
                            });
                            return queryContext;
                        })
                )
        ).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public String stepName() {
        return "chunk-retrieval";
    }
}
