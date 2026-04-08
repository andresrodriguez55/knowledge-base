package io.knowledge_copilot.service.filters.query.context;

import java.util.Map;

public record QueryTransformation(QueryTransformationType type,
                                  String value,
                                  Map<MetadataKind, Object> metadata) {
}
