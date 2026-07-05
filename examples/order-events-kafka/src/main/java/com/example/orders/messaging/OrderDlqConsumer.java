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

/**
 * Monitors the dead-letter topic. Records arriving here are an actionable signal —
 * log/alert and persist for triage; do NOT auto-replay without a root-cause fix.
 */
@Component
public class OrderDlqConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderDlqConsumer.class);

    @KafkaListener(topics = KafkaConfig.ORDERS_DLT, groupId = "order-dlq-monitor")
    public void onDeadLetter(
            @Payload OrderEvent event,
            @Header(name = KafkaHeaders.DLT_ORIGINAL_TOPIC, required = false) String originalTopic,
            @Header(name = KafkaHeaders.DLT_EXCEPTION_MESSAGE, required = false) String error,
            Acknowledgment ack) {

        log.error("DLQ message for order {} from topic {} failed: {}",
                event.orderId(), originalTopic, error);
        // TODO: alert + persist for triage.
        ack.acknowledge();
    }
}
