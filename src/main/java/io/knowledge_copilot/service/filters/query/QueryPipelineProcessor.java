package io.knowledge_copilot.service.filters.query;

import io.knowledge_copilot.service.filters.query.context.QueryContext;
import io.knowledge_copilot.service.filters.query.steps.QueryPipelineStep;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class QueryPipelineProcessor {
    private final QueryPipelineStep enterpriseRagPipeline;

    public Mono<QueryContext> execute(QueryContext queryContext) {
        return enterpriseRagPipeline.apply(queryContext)
                .doOnError(e -> log.error("Pipeline failed: ", e));
    }
}