package io.knowledge_copilot.data.dto.request;

import io.knowledge_copilot.data.enums.OutboxMessageType;
import io.knowledge_copilot.data.event.OutboxEvent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateOutboxRequestDto(@NotNull @Min(1) Long aggregateId,
                                     @NotNull OutboxMessageType messageType,
                                     @NotNull OutboxEvent payload) {
}
