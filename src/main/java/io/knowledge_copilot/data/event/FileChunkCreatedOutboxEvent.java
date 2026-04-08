package io.knowledge_copilot.data.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.knowledge_copilot.data.enums.OutboxMessageType;

import java.util.Map;
import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FileChunkCreatedOutboxEvent(
        Long fileId,
        String fileName,
        Long fileChunkId,
        String vectorId,
        Set<String> ldapGroupNameSet,
        Set<String> tagNameSet,
        String text,
        Map<String, Object> metadata) implements OutboxEvent {
    @Override
    public OutboxMessageType getOutboxMessageType() {
        return OutboxMessageType.DOCUMENT_CHUNK_CREATED;
    }
}
