package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.NotEmpty;

public record LogoutUserRequestDto(@NotEmpty String accessToken, @NotEmpty String refreshToken) {
}
