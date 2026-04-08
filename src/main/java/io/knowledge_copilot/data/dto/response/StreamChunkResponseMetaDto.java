package io.knowledge_copilot.data.dto.response;

import io.knowledge_copilot.service.filters.query.context.explanaible.ExplainableQueryMetadata;

public record StreamChunkResponseMetaDto(ExplainableQueryMetadata metadata)
        implements StreamChunkResponseContentDto {
}
