package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.NotEmpty;

public record CreateTagVectorRequestDto(@NotEmpty String id,
                                        @NotEmpty String content) {
}