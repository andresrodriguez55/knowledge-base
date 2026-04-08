package io.knowledge_copilot.data.dto.response;

import io.knowledge_copilot.data.enums.FileStatusCode;

public record GetAllFileResponseDto(Long id,
                                    String name,
                                    String extension,
                                    Long size,
                                    Integer totalChunks,
                                    Integer processedChunks,
                                    FileStatusCode statusCode) {
}
