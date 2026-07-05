package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import com.example.orders.event.OrderEvent;
import com.example.orders.messaging.OrderProducer;
import com.example.orders.service.OrderService;

@SpringBootTest
@EmbeddedKafka(partitions = 3, topics = { "orders", "orders.DLT" })
class OrderFlowTest {

    @Autowired
    private OrderProducer producer;

    @Autowired
    private OrderService orderService;

    @Autowired
    private EmbeddedKafkaBroker broker;

    @Test
    void happyPath_processesAndStoresOrder() {
        producer.send(new OrderEvent("order-1", "CREATED", new BigDecimal("19.99")));

        await().atMost(Duration.ofSeconds(15))
                .untilAsserted(() -> assertThat(orderService.findById("order-1")).isPresent());

        assertThat(orderService.findById("order-1"))
                .get()
                .extracting(OrderEvent::status)
                .isEqualTo("CREATED");
    }

    @Test
    void poisonMessage_routedToDlq() {
        // Business-invalid status → ValidationException → non-retryable → DLQ.
        producer.send(new OrderEvent("bad-1", "INVALID", new BigDecimal("5.00")));

        try (Consumer<String, byte[]> dlq = dlqConsumer()) {
            ConsumerRecord<String, byte[]> rec =
                    KafkaTestUtils.getSingleRecord(dlq, "orders.DLT", Duration.ofSeconds(15));

            assertThat(rec.key()).isEqualTo("bad-1");
            assertThat(new String(rec.headers()
                    .lastHeader(KafkaHeaders.DLT_ORIGINAL_TOPIC).value()))
                    .isEqualTo("orders");
        }
    }

    private Consumer<String, byte[]> dlqConsumer() {
        var props = KafkaTestUtils.consumerProps("dlq-test-" + UUID.randomUUID(), "true", broker);
        var factory = new DefaultKafkaConsumerFactory<String, byte[]>(
                props, new StringDeserializer(), new ByteArrayDeserializer());
        Consumer<String, byte[]> consumer = factory.createConsumer();
        consumer.subscribe(java.util.List.of("orders.DLT"));
        return consumer;
    }
}
