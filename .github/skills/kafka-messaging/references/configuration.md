# Kafka Configuration

Settle delivery guarantees and serialization **before** writing producer/consumer code.

## Delivery guarantees — pick first

| Goal | Producer | Consumer |
|------|----------|----------|
| No loss, no duplicates | `acks=all`, `enable.idempotence=true` | manual ack, idempotent logic |
| Lowest latency, tolerate loss | `acks=0` or `1` | auto-commit OK |
| Strict ordering per key | idempotence + single in-flight per key | single-threaded per partition |

**Rule of thumb:** at-least-once + idempotent consumer logic is the sane default.
Exactly-once end-to-end requires Kafka transactions and is rarely worth the cost.

## Spring Boot `application.yml`

```yaml
spring:
  kafka:
    bootstrap-servers: ${KAFKA_BROKERS:localhost:9092}
    producer:
      acks: all
      properties:
        enable.idempotence: true
        max.in.flight.requests.per.connection: 5
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
    consumer:
      group-id: order-service
      auto-offset-reset: earliest        # 'latest' to skip backlog on first start
      enable-auto-commit: false          # commit only after successful processing
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.ErrorHandlingDeserializer
      properties:
        spring.deserializer.value.delegate.class: org.springframework.kafka.support.serializer.JsonDeserializer
        spring.json.trusted.packages: "com.example.events"
    listener:
      ack-mode: manual                   # pair with Acknowledgment in the listener
      concurrency: 3                     # <= partition count
```

## Key settings explained

- **`enable.idempotence=true`** — dedupes producer retries; requires `acks=all`.
- **`ErrorHandlingDeserializer`** — wraps the real deserializer so a malformed
  payload becomes a recoverable error (routed to the error handler) instead of an
  infinite poison-pill loop.
- **`spring.json.trusted.packages`** — required for `JsonDeserializer`; scope it,
  never use `"*"` in production.
- **`auto-offset-reset`** — `earliest` reprocesses backlog; `latest` starts at the tip.
- **`concurrency`** — number of consumer threads; cap at the topic's partition count.

## Topic creation (provisioning)

```java
@Bean
TopicBuilder ordersTopic() {
    return TopicBuilder.name("orders")
        .partitions(6)
        .replicas(3)
        .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
        .build();
}
```

Partitions set the max parallelism and cannot be reduced later — size for peak.

## Anti-patterns

- `auto-commit=true` with slow processing → offsets advance before work completes → data loss.
- `acks=1` while claiming "no loss" → leader can ack then die before replication.
- Trusting all JSON packages → deserialization gadget risk.
