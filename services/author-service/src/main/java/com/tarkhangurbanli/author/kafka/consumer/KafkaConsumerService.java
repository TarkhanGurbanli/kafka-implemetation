package com.tarkhangurbanli.author.kafka.consumer;

import com.tarkhangurbanli.author.event.book.BookEvent;
import com.tarkhangurbanli.author.service.BookService;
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

    private final BookService bookService;

    @KafkaListener(
            topics = "${kafka.topics.book-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void consumeBookEvent(
            @Payload BookEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {

        try {
            log.info("Consumed book event from partition: {}, offset: {}, event: {}",
                    partition, offset, event);

            switch (event.eventType()) {
                case CREATED -> bookService.createBook(event);
                case UPDATED -> bookService.updateBook(event);
                case DELETED -> bookService.deleteBook(event);
                default -> log.warn("Unknown event type: {}", event.eventType());
            }

            // Manual commit after successful processing
            acknowledgment.acknowledge();
            log.info("Successfully processed book event with id: {}", event.bookId());

        } catch (Exception e) {
            log.error("Error processing book event: {}, error: {}", event, e.getMessage(), e);
            // Don't acknowledge - message will be reprocessed
            throw e;
        }
    }

}
