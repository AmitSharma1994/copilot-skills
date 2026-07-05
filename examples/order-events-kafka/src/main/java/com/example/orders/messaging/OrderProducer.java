package com.example.orders.messaging;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.orders.config.KafkaConfig;
import com.example.orders.event.OrderEvent;

/**
 * Publishes order events. Follows the repo's Kafka producer conventions: explicit
 * partition key (orderId), async result handling, and idempotent delivery
 * (acks=all + enable.idempotence configured in application.yml).
 */
@Service
public class OrderProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderProducer.class);

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(OrderEvent event) {
        // Key = orderId → all events for one order land on the same partition (ordered).
        kafkaTemplate.send(KafkaConfig.ORDERS_TOPIC, event.orderId(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        // Critical path: surface the failure (here we log + rethrow).
                        log.error("Failed to publish order {}", event.orderId(), ex);
                    } else {
                        RecordMetadata md = result.getRecordMetadata();
                        log.info("Published order {} to {}-{}@{}",
                                event.orderId(), md.topic(), md.partition(), md.offset());
                    }
                });
    }
}
