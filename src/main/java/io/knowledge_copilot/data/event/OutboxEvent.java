package io.knowledge_copilot.data.event;

import io.knowledge_copilot.data.enums.OutboxMessageType;

public interface OutboxEvent extends Event {
    OutboxMessageType getOutboxMessageType();
}
