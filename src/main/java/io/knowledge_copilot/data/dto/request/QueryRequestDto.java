package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record QueryRequestDto(@NotEmpty @Size(min = 1, max = 500) String query,
                              @NotEmpty String conversationId) {
}
