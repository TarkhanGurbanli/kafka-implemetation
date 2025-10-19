package com.tarkhangurbanli.author.kafka.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Generic method to publish events to Kafka topics
     * @param topic The topic to publish to
     * @param key The message key (usually entity ID)
     * @param event The event object to publish
     * @param <T> Generic type for any event
     */
    public <T> void publishEvent(String topic, String key, T event) {
        try {
            log.info("Publishing event to topic: {}, key: {}, event: {}", topic, key, event);

            CompletableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send(topic, key, event);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to publish event to topic: {}, key: {}, error: {}",
                            topic, key, ex.getMessage(), ex);
                } else {
                    log.info("Successfully published event to topic: {}, partition: {}, offset: {}",
                            topic, result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                }
            });
        } catch (Exception e) {
            log.error("Exception while publishing event to topic: {}, key: {}, error: {}",
                    topic, key, e.getMessage(), e);
            throw new RuntimeException("Failed to publish event", e);
        }
    }

}