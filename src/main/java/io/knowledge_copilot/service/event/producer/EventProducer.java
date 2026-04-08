package io.knowledge_copilot.service.event.producer;

import lombok.AllArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.util.StringUtils;

import java.util.concurrent.CompletableFuture;

@AllArgsConstructor
public abstract class EventProducer<V> {
    private final KafkaTemplate<String, V> kafkaTemplate;

    public CompletableFuture<SendResult<String, V>> send(String topic, V value) {
        return kafkaTemplate.send(topic, value);
    }
}
