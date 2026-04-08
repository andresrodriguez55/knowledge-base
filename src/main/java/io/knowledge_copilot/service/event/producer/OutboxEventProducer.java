package io.knowledge_copilot.service.event.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OutboxEventProducer extends EventProducer<String> {
    public OutboxEventProducer(KafkaTemplate<String, String> kafkaTemplate) {
        super(kafkaTemplate);
    }
}
