package io.knowledge_copilot.data.dto.response;

import io.knowledge_copilot.data.enums.FileStatusCode;

public record QueryFileStatusResponseDto(Long id,
                                         FileStatusCode status,
                                         Integer totalChunks,
                                         Integer processedChunks) {
}
