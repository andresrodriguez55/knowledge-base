package io.knowledge_copilot.service.event.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.knowledge_copilot.data.event.FileChunkCreatedOutboxEvent;
import io.knowledge_copilot.service.FileChunkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileChunkConsumer implements OutboxEventConsumer {
    private final ObjectMapper objectMapper;
    private final FileChunkService fileChunkService;

    @Override
    @RetryableTopic(
            attempts = "${kafka.topic.file-chunk-created.retry-attempts}",
            dltStrategy = DltStrategy.FAIL_ON_ERROR,
            backOff = @BackOff(
                    delayString = "#{${kafka.topic.file-chunk-created.retry-initial-delay}}",
                    multiplierString = "#{${kafka.topic.file-chunk-created.retry-multiplier}}",
                    maxDelayString = "#{${kafka.topic.file-chunk-created.retry-max-delay}}"))
    @KafkaListener(
            topics = "${kafka.topic.file-chunk-created.name}",
            groupId = "${kafka.topic.file-chunk-created.group-id}",
            concurrency = "${kafka.topic.file-chunk-created.concurrency}")
    public void consume(String payload) throws JsonProcessingException {
        FileChunkCreatedOutboxEvent event =
                objectMapper.readValue(payload, FileChunkCreatedOutboxEvent.class);
        fileChunkService.processChunk(
                event.fileId(),
                event.fileName(),
                event.fileChunkId(),
                event.vectorId(),
                event.ldapGroupNameSet(),
                event.tagNameSet(),
                event.text(),
                event.metadata());
    }

    @DltHandler
    public void dltHandler(String payload, Exception ex) {
        log.error("Message sent to DLT. Payload: {}", payload, ex);
    }
}
