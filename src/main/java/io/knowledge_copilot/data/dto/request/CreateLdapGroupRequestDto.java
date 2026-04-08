package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record CreateLdapGroupRequestDto(@NotEmpty @Size(min = 3) String name) {

}