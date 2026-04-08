package io.knowledge_copilot.service.filters.query.steps.composite;

import io.knowledge_copilot.service.filters.query.context.QueryContext;
import io.knowledge_copilot.service.filters.query.steps.QueryPipelineStep;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;

@RequiredArgsConstructor
public class SequentialPipelineStep implements QueryPipelineStep {
    private final List<QueryPipelineStep> sequentialSteps;

    @Override
    public Mono<QueryContext> apply(QueryContext queryContext) {
        Mono<QueryContext> flow = Mono.just(queryContext);
        for (QueryPipelineStep step : sequentialSteps) {
            flow = flow.flatMap(step::apply);
        }
        return flow;
    }

    @Override
    public String stepName() {
        return "sequential";
    }
}