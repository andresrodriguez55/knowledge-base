package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record RefreshUserRequestDto(@NotEmpty @Size(min = 20, max = 60) String refreshToken) {
}
