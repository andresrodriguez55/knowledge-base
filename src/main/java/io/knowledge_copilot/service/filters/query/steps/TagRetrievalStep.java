package io.knowledge_copilot.service.filters.query.steps;

import io.knowledge_copilot.config.ai.QueryProperties;
import io.knowledge_copilot.data.dto.request.GetAllVectorTagRequestDto;
import io.knowledge_copilot.data.dto.response.GetAllVectorTagResponseDto;
import io.knowledge_copilot.service.VectorService;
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
import java.util.stream.Collectors;

import static io.knowledge_copilot.service.filters.query.context.MetadataKind.TAGS;

@Component
@ConditionalOnProperty(
        prefix = "rag.pipeline.tag-retrieval",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
@RequiredArgsConstructor
public class TagRetrievalStep implements QueryPipelineStep {
    private final VectorService vectorService;
    private final QueryProperties queryProperties;
    private final ObservationRegistry observationRegistry;

    @Override
    public Mono<QueryContext> apply(QueryContext queryContext) {
        return Mono.fromCallable(() ->
                Observation.createNotStarted(stepName(), observationRegistry)
                        .observe(() ->
                                QueryStepExecutor.measure(queryContext, stepName(), () -> {
                                    Set<String> tags = vectorService.findAllTag(
                                                    new GetAllVectorTagRequestDto(
                                                            queryContext.getLatestValue(),
                                                            queryProperties.getTopKTags(),
                                                            queryProperties.getThresholdTags()))
                                            .stream()
                                            .map(GetAllVectorTagResponseDto::id)
                                            .collect(Collectors.toSet());

                                    queryContext.addTransformation(
                                            new QueryTransformation(
                                                    QueryTransformationType.TAG_BASED,
                                                    queryContext.getLatestValue(),
                                                    Map.of(TAGS, tags)));

                                    queryContext.getTags().addAll(tags);
                                    return queryContext;
                                })
                        )
        ).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public String stepName() {
        return "tag-retrieval";
    }
}
