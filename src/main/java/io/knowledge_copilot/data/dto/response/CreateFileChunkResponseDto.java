package io.knowledge_copilot.data.dto.response;

import io.knowledge_copilot.data.enums.FileChunkStatusCode;

public record CreateFileChunkResponseDto(Long id,
                                         Long fileId,
                                         String vectorId,
                                         FileChunkStatusCode statusCode) {
}
