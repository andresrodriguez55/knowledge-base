package io.knowledge_copilot.service.filters.query.steps;

import io.knowledge_copilot.service.filters.query.context.QueryContext;
import io.knowledge_copilot.service.filters.query.context.QueryTransformation;
import io.knowledge_copilot.service.filters.query.context.QueryTransformationType;
import io.knowledge_copilot.service.filters.query.enrichment.QueryEnrichmentProcessor;
import io.knowledge_copilot.service.filters.query.steps.support.QueryStepExecutor;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Collections;

@Component
@ConditionalOnProperty(
        prefix = "rag.pipeline.query-enrichment",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
@RequiredArgsConstructor
public class QueryEnrichmentStep implements QueryPipelineStep {
    private final QueryEnrichmentProcessor processor;
    private final ObservationRegistry observationRegistry;

    @Override
    public Mono<QueryContext> apply(QueryContext queryContext) {
        return Mono.fromCallable(() -> Observation.createNotStarted(stepName(), observationRegistry)
                .observe(() ->
                        QueryStepExecutor.measure(queryContext, stepName(), () -> {
                            String content = queryContext.getLatestValue();
                            String enriched = processor.enrich(new Document(content)).getText();
                            queryContext.addTransformation(
                                    new QueryTransformation(
                                            QueryTransformationType.ENRICHED,
                                            enriched,
                                            Collections.emptyMap()
                                    ));
                            return queryContext;
                        })
                )
        ).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public String stepName() {
        return "query-enrichment";
    }
}
