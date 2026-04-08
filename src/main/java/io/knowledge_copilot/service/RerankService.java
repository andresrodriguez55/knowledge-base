package io.knowledge_copilot.service;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.bulkhead.operator.BulkheadOperator;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.knowledge_copilot.config.ai.RerankProperties;
import io.knowledge_copilot.data.dto.request.RerankDocumentDto;
import io.knowledge_copilot.data.dto.request.RerankRequestDto;
import io.knowledge_copilot.data.dto.response.GetAllVectorChunkResponseDto;
import io.knowledge_copilot.data.dto.response.RerankResponseDto;
import io.knowledge_copilot.data.dto.response.RerankResultDto;
import io.knowledge_copilot.data.mapper.RerankMapper;
import io.knowledge_copilot.search.data.dto.GetAllBm25ResponseDto;
import io.knowledge_copilot.service.client.RerankClient;
import io.knowledge_copilot.service.resilience.BulkheadService;
import io.knowledge_copilot.service.resilience.CircuitBreakerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RerankService {
    private final RerankClient rerankClient;
    private final RerankMapper rerankMapper;
    private final RerankProperties rerankProperties;
    private final BulkheadService bulkheadService;
    private final CircuitBreakerService circuitBreakerService;

    public Mono<RerankResponseDto> rerank(String query,
                                          List<GetAllVectorChunkResponseDto> chunks,
                                          List<GetAllBm25ResponseDto> bm25Chunks) {
        CircuitBreaker circuitBreaker =
                circuitBreakerService.getCircuitBreaker(rerankProperties.getCircuitBreakerName());
        Bulkhead bulkhead = bulkheadService.getBulkhead(rerankProperties.getBulkheadName());
        return Mono.fromCallable(() -> {
                    List<RerankDocumentDto> rerankDocumentDtoList = new LinkedList<>();
                    rerankDocumentDtoList.addAll(rerankMapper.map(chunks, rerankMapper::toRerankDocumentDto));
                    rerankDocumentDtoList.addAll(rerankMapper.map(bm25Chunks, rerankMapper::toRerankDocumentDto));
                    return new RerankRequestDto(
                            query,
                            rerankDocumentDtoList,
                            rerankProperties.getTopN(),
                            rerankProperties.getReturnDocuments(),
                            rerankProperties.getNormalize());
                })
                .subscribeOn(Schedulers.parallel())
                .publishOn(Schedulers.boundedElastic())
                .flatMap(rerankClient::rerank)
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .transformDeferred(BulkheadOperator.of(bulkhead))
                .onErrorResume(e -> {
                    log.warn("Rerank failed, falling back to original ranking", e);
                    return Mono.just(buildFallbackResponse(query, chunks, bm25Chunks));
                });
    }

    private RerankResponseDto buildFallbackResponse(String query,
                                                    List<GetAllVectorChunkResponseDto> chunks,
                                                    List<GetAllBm25ResponseDto> bm25Chunks) {
        List<RerankResultDto> results = new LinkedList<>();
        int index = 0;

        for (GetAllVectorChunkResponseDto chunk : chunks) {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("filename", chunk.filename());
            metadata.put("fallback", true);
            results.add(new RerankResultDto(
                    index++,
                    chunk.score(),
                    String.valueOf(chunk.fileChunkId()),
                    chunk.text(),
                    metadata
            ));
        }

        for (GetAllBm25ResponseDto chunk : bm25Chunks) {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("filename", chunk.filename());
            metadata.put("fallback", true);
            results.add(new RerankResultDto(
                    index++,
                    Double.valueOf(chunk.score()),
                    String.valueOf(chunk.fileChunkId()),
                    chunk.text(),
                    metadata
            ));
        }

        return new RerankResponseDto(
                "fallback-original-ranking",
                query,
                results.size(),
                results.size(),
                results
        );
    }
}
