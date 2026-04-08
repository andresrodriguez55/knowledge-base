package io.knowledge_copilot.data.dto.response;

import io.knowledge_copilot.data.enums.FileStatusCode;

public record CreateFileResponseDto(Long id,
                                    String name,
                                    Long size,
                                    FileStatusCode statusCode) {
}
