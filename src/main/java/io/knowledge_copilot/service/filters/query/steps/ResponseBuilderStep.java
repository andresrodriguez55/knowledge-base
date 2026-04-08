package io.knowledge_copilot.service.filters.query.steps;

import io.knowledge_copilot.data.dto.enums.StreamChunkType;
import io.knowledge_copilot.data.dto.response.*;
import io.knowledge_copilot.data.mapper.ChatResponseMapper;
import io.knowledge_copilot.service.advisors.AdvisorFactory;
import io.knowledge_copilot.service.filters.query.context.explanaible.ExplainableMetadataFactory;
import io.knowledge_copilot.service.filters.query.context.explanaible.ExplainableQueryMetadata;
import io.knowledge_copilot.service.filters.query.context.QueryContext;
import io.knowledge_copilot.service.filters.query.context.retrieved.RetrievedChunkMetadata;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ResponseBuilderStep implements QueryPipelineStep {
    private final ChatClient chatClient;
    private final AdvisorFactory advisorFactory;
    private final ChatResponseMapper chatResponseMapper;
    private final ExplainableMetadataFactory explainableMetadataFactory;
    private final ObservationRegistry observationRegistry;

    @Override
    public Mono<QueryContext> apply(QueryContext queryContext) {
        ExplainableQueryMetadata metadata = explainableMetadataFactory.build(queryContext);
        queryContext.setExplainableMetadata(metadata);

        Flux<ServerSentEvent<StreamChunkResponseDto>> metaFlux =
                Flux.just(toEvent(new StreamChunkResponseDto(
                        StreamChunkType.META,
                        new StreamChunkResponseMetaDto(metadata)
                )));

        List<RetrievedChunkMetadata> selectedChunks = metadata.getRetrievedChunks()
                .stream()
                .filter(RetrievedChunkMetadata::isSelectedForAnswer)
                .sorted(Comparator.comparing(
                        RetrievedChunkMetadata::getFinalScore,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        Flux<ServerSentEvent<StreamChunkResponseDto>> citationFlux =
                Flux.fromIterable(selectedChunks)
                        .map(chunk -> new StreamChunkResponseDto(
                                StreamChunkType.CITATION,
                                new StreamChunkResponseCitationDto(
                                        chunk.getFilename(),
                                        chunk.getFileChunkId(),
                                        chunk.getFinalScore(),
                                        chunk.getScoreLevel(),
                                        chunk.getSelectionReason()
                                )))
                        .map(this::toEvent)
                        .subscribeOn(Schedulers.parallel());

        String finalQueryForLlm = queryContext.getLatestValue();
        String systemPrompt = buildSystemPrompt(selectedChunks);

        Observation observation = Observation.createNotStarted(stepName(), observationRegistry);
        Flux<ServerSentEvent<StreamChunkResponseDto>> llmFlux =
                chatClient
                        .prompt()
                        .advisors(a -> a
                                .param(ChatMemory.CONVERSATION_ID, queryContext.getRequest().conversationId())
                                .advisors(advisorFactory.createChatMemoryAdvisor(
                                        queryContext.getRequest().conversationId())))
                        .system(systemPrompt)
                        .user(finalQueryForLlm)
                        .stream()
                        .chatResponse()
                        .map(chatResponseMapper::toStreamChunkResponseDto)
                        .map(dto -> new StreamChunkResponseDto(StreamChunkType.TEXT, dto.content()))
                        .map(this::toEvent)
                        .doOnSubscribe(sub -> observation.start())
                        .doOnError(observation::error)
                        .doOnComplete(observation::stop)
                        .subscribeOn(Schedulers.boundedElastic());

        Flux<ServerSentEvent<StreamChunkResponseDto>> finishFlux =
                Flux.just(toEvent(new StreamChunkResponseDto(
                        StreamChunkType.FINISH,
                        new StreamChunkResponseFinishDto("completed")
                )));

        queryContext.setResponseFlux(Flux.concat(metaFlux, citationFlux, llmFlux, finishFlux));
        return Mono.just(queryContext);
    }

    @Override
    public String stepName() {
        return "llm";
    }

    private String buildSystemPrompt(List<RetrievedChunkMetadata> selectedChunks) {
        StringBuilder sb = new StringBuilder();
        sb.append("""
                You are an enterprise knowledge assistant.
                Answer ONLY from the provided evidence.
                If evidence is insufficient, say so clearly.
                Prefer precise, structured, factual answers.
                Evidence:
                """);

        for (RetrievedChunkMetadata chunk : selectedChunks) {
            sb.append("\n---\n")
                    .append("fileChunkId=").append(chunk.getFileChunkId()).append("\n")
                    .append("filename=").append(chunk.getFilename()).append("\n")
                    .append("score=").append(chunk.getFinalScore()).append("\n")
                    .append(chunk.getText()).append("\n");
        }

        return sb.toString();
    }

    private ServerSentEvent<StreamChunkResponseDto> toEvent(StreamChunkResponseDto dto) {
        return ServerSentEvent.<StreamChunkResponseDto>builder()
                .data(dto)
                .build();
    }
}
