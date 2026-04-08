package io.knowledge_copilot.service.filters.query.context.explanaible;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfidenceMetadata {
    private ConfidenceLevel level;
    private Double score;
    private String explanation;
}
