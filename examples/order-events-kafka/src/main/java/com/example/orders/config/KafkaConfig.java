package com.example.orders.config;

import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.DeserializationException;
import org.springframework.util.backoff.ExponentialBackOffWithMaxRetries;

import com.example.orders.exception.ValidationException;

/**
 * Kafka topology + failure policy. The {@link DefaultErrorHandler} bean is picked up
 * automatically by Spring Boot's auto-configured listener container factory.
 */
@Configuration
public class KafkaConfig {

    public static final String ORDERS_TOPIC = "orders";
    public static final String ORDERS_DLT = "orders.DLT";

    private static final Logger log = LoggerFactory.getLogger(KafkaConfig.class);

    @Bean
    public org.apache.kafka.clients.admin.NewTopic ordersTopic() {
        return TopicBuilder.name(ORDERS_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    public org.apache.kafka.clients.admin.NewTopic ordersDltTopic() {
        return TopicBuilder.name(ORDERS_DLT).partitions(3).replicas(1).build();
    }

    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> template) {
        // Route exhausted/poison records to "<topic>.DLT" on the same partition.
        var recoverer = new DeadLetterPublishingRecoverer(template,
                (record, ex) -> new TopicPartition(record.topic() + ".DLT", record.partition()));

        // Retry transient failures 3x with exponential backoff, then dead-letter.
        var backOff = new ExponentialBackOffWithMaxRetries(3);
        backOff.setInitialInterval(1000L);
        backOff.setMultiplier(2.0);
        backOff.setMaxInterval(10_000L);

        var handler = new DefaultErrorHandler(recoverer, backOff);

        // Business-invalid / malformed records can never succeed → DLQ immediately.
        handler.addNotRetryableExceptions(
                ValidationException.class,
                DeserializationException.class,
                IllegalArgumentException.class);

        handler.setRetryListeners((record, ex, attempt) ->
                log.warn("Retry {} for {}-{}@{}: {}",
                        attempt, record.topic(), record.partition(), record.offset(), ex.getMessage()));

        return handler;
    }
}
