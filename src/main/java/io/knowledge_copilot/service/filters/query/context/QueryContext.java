package io.knowledge_copilot.service.filters.query.context;

import io.knowledge_copilot.data.dto.request.QueryRequestDto;
import io.knowledge_copilot.data.dto.response.GetAllVectorChunkResponseDto;
import io.knowledge_copilot.data.dto.response.RerankedChunkDto;
import io.knowledge_copilot.data.dto.response.StreamChunkResponseDto;
import io.knowledge_copilot.search.data.dto.GetAllBm25ResponseDto;
import io.knowledge_copilot.security.context.UserContext;
import io.knowledge_copilot.service.filters.query.context.explanaible.ExplainableQueryMetadata;
import io.knowledge_copilot.service.filters.query.context.retrieved.RetrievedChunkMetadata;
import lombok.*;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryContext {
    private UserContext userContext;
    private QueryRequestDto request;

    @Builder.Default
    private Deque<QueryTransformation> transformations = new ConcurrentLinkedDeque<>();

    @Builder.Default
    private Set<String> tags = ConcurrentHashMap.newKeySet();

    @Builder.Default
    private Set<String> keywords = ConcurrentHashMap.newKeySet();

    @Builder.Default
    private List<GetAllVectorChunkResponseDto> chunks = new CopyOnWriteArrayList<>();

    @Builder.Default
    private List<GetAllBm25ResponseDto> bm25Chunks = new CopyOnWriteArrayList<>();

    @Builder.Default
    private List<RerankedChunkDto> rerankedChunks = new CopyOnWriteArrayList<>();

    @Builder.Default
    private Map<Long, RetrievedChunkMetadata> retrievedChunkMap = new ConcurrentHashMap<>();

    @Builder.Default
    private List<PipelineStepMetric> stepMetrics = new CopyOnWriteArrayList<>();

    private ExplainableQueryMetadata explainableMetadata;
    private Flux<ServerSentEvent<StreamChunkResponseDto>> responseFlux;

    public String getLatestValue() {
        QueryTransformation last = transformations.peekLast();
        return last != null ? last.value() : request.query();
    }

    public void addTransformation(QueryTransformation transformation) {
        transformations.addLast(transformation);
    }

    public RetrievedChunkMetadata getOrCreateChunk(Long fileChunkId, String filename, String text) {
        if (fileChunkId == null) {
            return RetrievedChunkMetadata.builder()
                    .filename(filename)
                    .text(text)
                    .build();
        }

        return retrievedChunkMap.computeIfAbsent(fileChunkId,
                id -> RetrievedChunkMetadata.builder()
                        .fileChunkId(fileChunkId)
                        .filename(filename)
                        .text(text)
                        .build()
        );
    }
}
