package com.tarkhangurbanli.book.kafka.consumer;

import com.tarkhangurbanli.book.event.author.AuthorEvent;
import com.tarkhangurbanli.book.service.AuthorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final AuthorService authorService;

    @KafkaListener(
            topics = "${kafka.topics.author-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void consumeAuthorEvent(
            @Payload AuthorEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {

        try {
            log.info("Consumed author event from partition: {}, offset: {}, event: {}",
                    partition, offset, event);

            switch (event.eventType()) {
                case CREATED -> authorService.create(event);
                case UPDATED -> authorService.update(event);
                case DELETED -> authorService.delete(event);
                default -> log.warn("Unknown event type: {}", event.eventType());
            }

            // Manual commit after successful processing
            acknowledgment.acknowledge();
            log.info("Successfully processed author event with id: {}", event.authorId());

        } catch (Exception e) {
            log.error("Error processing author event: {}, error: {}", event, e.getMessage(), e);
            // Don't acknowledge - message will be reprocessed
            throw e;
        }
    }

}
