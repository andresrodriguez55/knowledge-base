package io.knowledge_copilot.service.client;

import io.knowledge_copilot.data.dto.request.RerankRequestDto;
import io.knowledge_copilot.data.dto.response.RerankResponseDto;
import reactor.core.publisher.Mono;

public interface RerankClient {
    Mono<RerankResponseDto> rerank(RerankRequestDto request);
}