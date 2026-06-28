# Kafka Integration Testing

Prove the real flow — produce, consume, retry, and DLQ routing — against an actual
broker. Two options: **Testcontainers** (real Kafka in Docker, highest fidelity) or
**`@EmbeddedKafka`** (in-JVM, faster, no Docker).

## Option A — Testcontainers (recommended)

```java
@SpringBootTest
@Testcontainers
class OrderFlowIT {

    @Container
    static KafkaContainer kafka =
        new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.6.0"));

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired OrderProducer producer;
    @Autowired OrderRepository repository;

    @Test
    void happyPath_persistsOrder() {
        producer.send(new OrderEvent("order-1", "CREATED"));

        await().atMost(Duration.ofSeconds(10))
            .untilAsserted(() ->
                assertThat(repository.findById("order-1")).isPresent());
    }
}
```

## Option B — `@EmbeddedKafka` (fast, no Docker)

```java
@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = { "orders", "orders.DLT" })
class OrderConsumerTest {
    // @EmbeddedKafka injects spring.kafka.bootstrap-servers automatically
}
```

## Testing the DLQ path

The critical test: a poison message must land in the DLQ after retries are exhausted.

```java
@Test
void poisonMessage_routedToDlq() {
    // a payload that always fails processing (e.g., triggers a fatal exception)
    producer.send(new OrderEvent("bad-1", "INVALID"));

    try (Consumer<String, byte[]> dlq = dlqConsumer("orders.DLT")) {
        ConsumerRecord<String, byte[]> rec =
            KafkaTestUtils.getSingleRecord(dlq, "orders.DLT", Duration.ofSeconds(15));

        assertThat(rec.key()).isEqualTo("bad-1");
        assertThat(new String(rec.headers()
            .lastHeader("kafka_dlt-original-topic").value()))
            .isEqualTo("orders");
    }
}
```

## Practices that keep Kafka tests reliable

- **Await, don't sleep.** Kafka is async — use Awaitility (`await().untilAsserted`)
  instead of `Thread.sleep`, which is flaky and slow.
- **Unique consumer group per test** so tests don't steal each other's offsets.
- **`auto-offset-reset=earliest`** in tests so the consumer sees records produced
  before it subscribed.
- **Assert offset commit / DLQ headers**, not just the side effect, when testing
  retry and error handling specifically.
- Prefer **Testcontainers in CI** for real-broker behavior; `@EmbeddedKafka` for fast
  local unit-ish tests.

## Anti-patterns

- `Thread.sleep` to "wait for" a message → flaky, slow tests.
- Reusing one consumer group across tests → offset interference.
- Only testing the happy path → retry/DLQ regressions ship unnoticed.
