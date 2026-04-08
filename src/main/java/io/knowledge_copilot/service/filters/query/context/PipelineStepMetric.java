package io.knowledge_copilot.service.filters.query.context;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PipelineStepMetric {
    private String step;
    private long durationMs;
    private boolean success;
    private String details;
}
