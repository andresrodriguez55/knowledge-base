package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthenticateUserRequestDto(@NotBlank @Size(min = 3, max = 20) String username,
                                         @NotBlank @Size(min = 3, max = 20) String password) {

}