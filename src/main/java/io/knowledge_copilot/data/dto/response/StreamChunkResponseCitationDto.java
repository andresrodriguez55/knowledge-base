package io.knowledge_copilot.data.dto.response;

import io.knowledge_copilot.service.filters.query.context.retrieved.CitationScoreLevel;

public record StreamChunkResponseCitationDto(String filename,
                                             Long fileChunkId,
                                             Double score,
                                             CitationScoreLevel scoreLevel,
                                             String selectionReason)
        implements StreamChunkResponseContentDto {
}
