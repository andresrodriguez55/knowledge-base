package io.knowledge_copilot.service.filters.query.context.explanaible;

import io.knowledge_copilot.service.filters.query.context.MetadataKind;
import io.knowledge_copilot.service.filters.query.context.QueryTransformationType;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryTransformationView {
    private QueryTransformationType type;
    private String value;
    private Map<MetadataKind, Object> metadata;
}
