# Kafka Producer

Send records reliably with an explicit key, async result handling, and idempotence.

## Basic producer

```java
@Service
public class OrderProducer {

    private static final String TOPIC = "orders";
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(OrderEvent event) {
        // Key = aggregate id → all events for one order land on the same partition
        // (preserves per-order ordering).
        kafkaTemplate.send(TOPIC, event.orderId(), event)
            .whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to publish order {}", event.orderId(), ex);
                    // surface the failure: rethrow, store in outbox, or alert
                } else {
                    RecordMetadata md = result.getRecordMetadata();
                    log.info("Published order {} to {}-{}@{}",
                        event.orderId(), md.topic(), md.partition(), md.offset());
                }
            });
    }
}
```

## Why a partition key matters

- **Same key → same partition → ordered.** Use a stable business id (orderId, userId).
- **No key → round-robin.** Higher throughput, but no ordering guarantee.
- Hot keys create skewed partitions; pick a key with good cardinality.

## Reliability checklist

- `acks=all` + `enable.idempotence=true` (see [configuration](./configuration.md)) —
  safe retries without duplicates.
- **Never** treat `send()` as fire-and-forget in critical paths — always handle the
  returned `CompletableFuture`.
- For atomicity with a DB write, use the **transactional outbox** pattern (write the
  event to an outbox table in the same DB transaction, relay to Kafka separately).
  Do not do a DB commit and a Kafka send as if they were one atomic unit.

## Headers (correlation, tracing)

```java
ProducerRecord<String, OrderEvent> record =
    new ProducerRecord<>(TOPIC, event.orderId(), event);
record.headers().add("correlation-id", correlationId.getBytes(UTF_8));
kafkaTemplate.send(record);
```

## Anti-patterns

- Fire-and-forget `send()` with no result handling on a critical path.
- Dual-write (DB + Kafka) without an outbox → inconsistency on partial failure.
- Using a low-cardinality key (e.g., country) → partition hotspots.
