package io.knowledge_copilot.service.filters.query.steps;

import io.knowledge_copilot.service.LuceneKeywordExtractor;
import io.knowledge_copilot.service.filters.query.context.MetadataKind;
import io.knowledge_copilot.service.filters.query.context.QueryContext;
import io.knowledge_copilot.service.filters.query.context.QueryTransformation;
import io.knowledge_copilot.service.filters.query.context.QueryTransformationType;
import io.knowledge_copilot.service.filters.query.steps.support.QueryStepExecutor;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Map;
import java.util.Set;

@Component
@ConditionalOnProperty(
        prefix = "rag.pipeline.keyword-extraction",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
@RequiredArgsConstructor
public class KeywordExtractionStep implements QueryPipelineStep {
    private final LuceneKeywordExtractor extractor;
    private final ObservationRegistry observationRegistry;

    @Override
    public Mono<QueryContext> apply(QueryContext queryContext) {
        return Mono.fromCallable(() -> Observation.createNotStarted(stepName(), observationRegistry)
                .observe(() ->
                        QueryStepExecutor.measure(queryContext, stepName(), () -> {
                            Set<String> keywords = extractor.extract(queryContext.getLatestValue());
                            queryContext.addTransformation(
                                    new QueryTransformation(
                                            QueryTransformationType.KEYWORD_BASED,
                                            queryContext.getLatestValue(),
                                            Map.of(MetadataKind.KEYWORDS, keywords)));
                            queryContext.getKeywords().addAll(keywords);
                            return queryContext;
                        })
                )
        ).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public String stepName() {
        return "keyword-extraction";
    }
}
