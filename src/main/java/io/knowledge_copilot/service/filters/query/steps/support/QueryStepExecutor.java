package io.knowledge_copilot.service.filters.query.steps.support;

import io.knowledge_copilot.service.filters.query.context.PipelineStepMetric;
import io.knowledge_copilot.service.filters.query.context.QueryContext;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public final class QueryStepExecutor {
    private QueryStepExecutor() {
    }

    public static <T> T measure(QueryContext queryContext,
                                String stepName,
                                Supplier<T> action) {
        long startNanoSeconds = System.nanoTime();
        try {
            T result = action.get();
            queryContext.getStepMetrics().add(
                    PipelineStepMetric.builder()
                            .step(stepName)
                            .durationMs(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanoSeconds))
                            .success(true)
                            .build());
            return result;
        } catch (Exception ex) {
            queryContext.getStepMetrics().add(
                    PipelineStepMetric.builder()
                            .step(stepName)
                            .durationMs(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanoSeconds))
                            .success(false)
                            .details(ex.getMessage())
                            .build());
            throw ex;
        }
    }
}
