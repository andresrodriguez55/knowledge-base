package io.knowledge_copilot.service;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.reactor.bulkhead.operator.BulkheadOperator;
import io.github.resilience4j.reactor.ratelimiter.operator.RateLimiterOperator;
import io.knowledge_copilot.config.ai.QueryProperties;
import io.knowledge_copilot.data.dto.request.QueryRequestDto;
import io.knowledge_copilot.data.dto.response.StreamChunkResponseDto;
import io.knowledge_copilot.security.context.UserContext;
import io.knowledge_copilot.service.filters.query.QueryPipelineProcessor;
import io.knowledge_copilot.service.filters.query.context.QueryContext;
import io.knowledge_copilot.service.filters.query.context.QueryTransformation;
import io.knowledge_copilot.service.filters.query.context.QueryTransformationType;
import io.knowledge_copilot.service.resilience.BulkheadService;
import io.knowledge_copilot.service.resilience.RateLimiterService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Flux;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

@Validated
@Service
@RequiredArgsConstructor
@Slf4j
public class QueryService {
    private final QueryProperties queryProperties;
    private final BulkheadService bulkheadService;
    private final RateLimiterService rateLimiterService;
    private final QueryPipelineProcessor queryPipelineProcessor;

    /* todo
     * SummaryMetadataEnricher
     * TranslationQueryTransformer
     * ContextualQueryAugmenter
     * MultiQueryExpander
     *
     * */

    //todo rate limiter via redis
    //todo fix cannot call another apis until messages end
    public Flux<ServerSentEvent<StreamChunkResponseDto>> executeAsStreaming(
            @NotNull UserContext userContext,
            @Valid QueryRequestDto queryRequestDto) {
        Bulkhead bulkhead = bulkheadService.getBulkhead(queryProperties.getBulkheadName());
        RateLimiter rateLimiter = rateLimiterService.getRateLimiter(
                queryProperties.getRateLimiterPrefixName(),
                userContext.getUsername());

        QueryContext queryContext = QueryContext.builder()
                .userContext(userContext)
                .request(queryRequestDto)
                .transformations(new LinkedList<>(
                        List.of(
                                new QueryTransformation(
                                        QueryTransformationType.ORIGINAL,
                                        queryRequestDto.query(),
                                        Collections.emptyMap()))))
                .build();
        return queryPipelineProcessor.execute(queryContext)
                .flatMapMany(QueryContext::getResponseFlux)
                .transformDeferred(BulkheadOperator.of(bulkhead))
                .transformDeferred(RateLimiterOperator.of(rateLimiter));
    }
}
