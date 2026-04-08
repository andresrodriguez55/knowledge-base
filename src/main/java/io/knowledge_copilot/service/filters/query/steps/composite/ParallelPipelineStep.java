package io.knowledge_copilot.service.filters.query.steps.composite;

import io.knowledge_copilot.service.filters.query.context.QueryContext;
import io.knowledge_copilot.service.filters.query.steps.QueryPipelineStep;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;

@RequiredArgsConstructor
public class ParallelPipelineStep implements QueryPipelineStep {
    private final List<QueryPipelineStep> parallelSteps;

    @Override
    public Mono<QueryContext> apply(QueryContext queryContext) {
        List<Mono<QueryContext>> stepMonos = parallelSteps.stream()
                .map(step -> step.apply(queryContext))
                .toList();
        return Mono.when(stepMonos).thenReturn(queryContext);
    }

    @Override
    public String stepName() {
        return "parallel";
    }
}