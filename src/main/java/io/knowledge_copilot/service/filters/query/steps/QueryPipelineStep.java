package io.knowledge_copilot.service.filters.query.steps;

import io.knowledge_copilot.service.filters.query.context.QueryContext;
import reactor.core.publisher.Mono;

public interface QueryPipelineStep {
    Mono<QueryContext> apply(QueryContext queryContext);

    String stepName();
}
