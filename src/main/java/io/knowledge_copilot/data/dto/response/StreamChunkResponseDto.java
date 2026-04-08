package io.knowledge_copilot.data.dto.response;

import io.knowledge_copilot.data.dto.enums.StreamChunkType;

public record StreamChunkResponseDto(StreamChunkType type, StreamChunkResponseContentDto content) {
}
