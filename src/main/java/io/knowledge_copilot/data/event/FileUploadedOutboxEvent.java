package io.knowledge_copilot.data.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.knowledge_copilot.data.enums.OutboxMessageType;

import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FileUploadedOutboxEvent(Long id,
                                      String fileName,
                                      Long storageObjectId,
                                      Set<String> ldapGroupNameSet,
                                      Set<Long> tagIdSet) implements OutboxEvent {
    @Override
    public OutboxMessageType getOutboxMessageType() {
        return OutboxMessageType.DOCUMENT_UPLOADED;
    }
}
