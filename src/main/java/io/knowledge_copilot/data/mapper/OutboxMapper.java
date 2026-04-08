package io.knowledge_copilot.data.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.knowledge_copilot.data.dto.request.CreateOutboxRequestDto;
import io.knowledge_copilot.data.entity.Outbox;
import io.knowledge_copilot.data.enums.OutboxStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxMapper {
    private final ObjectMapper objectMapper;

    public Outbox toPendingOutbox(CreateOutboxRequestDto dto) throws JsonProcessingException {
        Outbox outbox = new Outbox();
        outbox.setAggregateId(dto.aggregateId());
        outbox.setMessageType(dto.messageType());
        outbox.setPayload(objectMapper.writeValueAsString(dto.payload()));
        outbox.setStatus(OutboxStatus.PENDING);
        return outbox;
    }
}
