package io.knowledge_copilot.service.event.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.knowledge_copilot.data.event.FileUploadedOutboxEvent;
import io.knowledge_copilot.service.FileChunkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileConsumer implements OutboxEventConsumer {
    private final ObjectMapper objectMapper;
    private final FileChunkService fileChunkService;

    @Override
    @RetryableTopic(
            attempts = "${kafka.topic.file-uploaded.retry-attempts}",
            dltStrategy = DltStrategy.FAIL_ON_ERROR)
    @KafkaListener(
            topics = "${kafka.topic.file-uploaded.name}",
            groupId = "${kafka.topic.file-uploaded.group-id}",
            concurrency = "${kafka.topic.file-uploaded.concurrency}")
    public void consume(String payload) throws JsonProcessingException {
        FileUploadedOutboxEvent fileUploadedOutboxEvent =
                objectMapper.readValue(payload, FileUploadedOutboxEvent.class);
        fileChunkService.chunk(
                fileUploadedOutboxEvent.id(),
                fileUploadedOutboxEvent.fileName(),
                fileUploadedOutboxEvent.storageObjectId(),
                fileUploadedOutboxEvent.ldapGroupNameSet(),
                fileUploadedOutboxEvent.tagIdSet());
    }

    @DltHandler
    public void dltHandler(String payload, Exception ex) {
        log.error("Message sent to DLT. Payload: {}", payload, ex);
    }
}
