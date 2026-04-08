package io.knowledge_copilot.service.event.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;

public interface OutboxEventConsumer extends EventConsumer {
    void consume(String payload) throws JsonProcessingException;
}
