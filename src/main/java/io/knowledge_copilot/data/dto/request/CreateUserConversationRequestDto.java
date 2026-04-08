package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record CreateUserConversationRequestDto(@NotEmpty @Size(min = 3, max = 255) String username,
                                               @NotEmpty String conversationId,
                                               @NotEmpty @Size(min = 5, max = 255) String title) {
}
