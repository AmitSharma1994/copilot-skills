package com.example.orders.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import com.example.orders.config.KafkaConfig;
import com.example.orders.event.OrderEvent;
import com.example.orders.service.OrderService;

/**
 * Consumes order events. Follows the repo's Kafka consumer conventions: manual ack
 * after successful processing, idempotent handling (OrderService upserts by key), and
 * no silent catches — exceptions bubble to the DefaultErrorHandler which decides
 * retry vs. DLQ.
 */
@Component
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    private final OrderService orderService;

    public OrderConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(topics = KafkaConfig.ORDERS_TOPIC, groupId = "order-service")
    public void onMessage(
            @Payload OrderEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment ack) {

        log.info("Processing order {} (p{}@{})", event.orderId(), partition, offset);

        orderService.process(event); // throws on failure; error handler decides retry/DLQ

        ack.acknowledge(); // commit offset ONLY after success
    }
}
