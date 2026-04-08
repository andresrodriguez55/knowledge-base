package io.knowledge_copilot.data.dto.response;

import jakarta.validation.constraints.NotEmpty;

public record GetUserConversationMessageResponseDto(@NotEmpty String content,
                                                    boolean isUser) {
}
