package io.knowledge_copilot.service.scheduler;

import io.knowledge_copilot.data.entity.Outbox;
import io.knowledge_copilot.data.enums.FileChunkStatusCode;
import io.knowledge_copilot.data.enums.FileStatusCode;
import io.knowledge_copilot.data.enums.OutboxStatus;
import io.knowledge_copilot.data.repository.FileChunkRepository;
import io.knowledge_copilot.data.repository.FileRepository;
import io.knowledge_copilot.data.repository.OutboxRepository;
import io.knowledge_copilot.service.GlobalLockService;
import io.knowledge_copilot.service.event.producer.OutboxEventProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxScheduler {
    private static final String OUTBOX_SYNCHRONIZATION = "OUTBOX_PROCESSING";

    private final OutboxRepository outboxRepository;
    private final OutboxEventProducer outboxEventProducer;
    private final GlobalLockService globalLockService;
    private final FileRepository fileRepository;
    private final FileChunkRepository fileChunkRepository;

    @Scheduled(fixedDelay = 1000)
    public void publish() {
        Runnable task = () -> outboxRepository.findTop100ByStatusOrderByCreatedDateAsc(OutboxStatus.PENDING)
                .forEach(outbox -> {
                    try {
                        outboxEventProducer.send(
                                outbox.getMessageType().name(),
                                outbox.getPayload()).get();
                        outbox.setStatus(OutboxStatus.SENT);
                    } catch (Exception e) {
                        handleTerminalFailure(outbox);
                        outbox.setStatus(OutboxStatus.FAILED);
                    }
                });
        globalLockService.executeTransactionalWithLock(OUTBOX_SYNCHRONIZATION, task);
    }

    private void handleTerminalFailure(Outbox outbox) {
        switch (outbox.getMessageType()) {
            case DOCUMENT_CHUNK_CREATED -> {
                fileChunkRepository.updateStatus(outbox.getAggregateId(), FileChunkStatusCode.FAILED);
                fileRepository.updateStatusByFileChunkId(outbox.getAggregateId(), FileStatusCode.FAILED);
            }
            case DOCUMENT_UPLOADED -> {
                fileRepository.updateStatus(outbox.getAggregateId(), FileStatusCode.FAILED);
            }
        }
    }
}
