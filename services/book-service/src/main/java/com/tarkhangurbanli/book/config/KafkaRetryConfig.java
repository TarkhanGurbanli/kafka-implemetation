package com.tarkhangurbanli.book.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Slf4j
@Configuration
public class KafkaRetryConfig {

    @Value("${kafka.topics.author-events}")
    private String authorEventsTopic;

    @Bean
    public NewTopic authorEventsDltTopic() {
        return TopicBuilder.name(authorEventsTopic + ".DLT")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "2592000000") // 30 days for DLT
                .build();
    }

    @Bean
    public CommonErrorHandler errorHandler(KafkaTemplate<String, Object> kafkaTemplate) {
        // Dead Letter Publishing Recoverer - failed messages go to DLT
        DefaultErrorHandler errorHandler = getDefaultErrorHandler(kafkaTemplate);

        // Add exceptions that should not be retried (non-recoverable)
        errorHandler.addNotRetryableExceptions(
                IllegalArgumentException.class,
                org.springframework.kafka.support.serializer.DeserializationException.class
        );

        // Log all retry attempts
        errorHandler.setRetryListeners((record, ex, deliveryAttempt) ->
                log.warn("Retry attempt {} for topic: {}, partition: {}, offset: {}, error: {}",
                        deliveryAttempt, record.topic(), record.partition(), record.offset(), ex.getMessage())
        );

        return errorHandler;
    }

    private static DefaultErrorHandler getDefaultErrorHandler(KafkaTemplate<String, Object> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
                (record, ex) -> {
                    log.error("Message processing failed after retries. Sending to DLT. Topic: {}, Partition: {}, Offset: {}, Error: {}",
                            record.topic(), record.partition(), record.offset(), ex.getMessage());
                    return new org.apache.kafka.common.TopicPartition(record.topic() + ".DLT", record.partition());
                });

        // Fixed BackOff: 3 retries with 5 seconds interval
        // Total retry time: 3 attempts * 5 seconds = 15 seconds
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(
                recoverer,
                new FixedBackOff(5000L, 3L) // 5 seconds interval, 3 retries
        );
        return errorHandler;
    }

}