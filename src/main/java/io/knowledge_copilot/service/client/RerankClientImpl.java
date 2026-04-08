package io.knowledge_copilot.service.client;

import io.knowledge_copilot.data.dto.request.RerankRequestDto;
import io.knowledge_copilot.data.dto.response.RerankResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class RerankClientImpl implements RerankClient {
    private final WebClient rerankWebClient;

    @Override
    public Mono<RerankResponseDto> rerank(RerankRequestDto request) {
        return rerankWebClient
                .post()
                .uri("/v1/rerank")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(RerankResponseDto.class);
    }
}