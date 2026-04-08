package io.knowledge_copilot.data.entity;

import io.knowledge_copilot.data.enums.OutboxMessageType;
import io.knowledge_copilot.data.enums.OutboxStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Outbox extends BaseEntity {
    private Long aggregateId;
    @Enumerated(EnumType.STRING)
    private OutboxMessageType messageType;
    private String payload;
    @Enumerated(EnumType.STRING)
    private OutboxStatus status;
}
