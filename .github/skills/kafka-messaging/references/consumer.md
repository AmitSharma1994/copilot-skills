# Kafka Consumer

Consume records with `@KafkaListener`, commit offsets only after successful work,
and keep processing **idempotent** (records may be redelivered).

## Manual-ack consumer (at-least-once)

```java
@Component
public class OrderConsumer {

    @KafkaListener(topics = "orders", groupId = "order-service")
    public void onMessage(
            @Payload OrderEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment ack) {

        log.info("Processing order {} (p{}@{})", event.orderId(), partition, offset);

        process(event);   // do the work; throw on failure (error handler decides)

        ack.acknowledge(); // commit offset ONLY after success
    }
}
```

Requires `listener.ack-mode: manual` and `enable-auto-commit: false`
(see [configuration](./configuration.md)).

## Idempotency — non-negotiable

At-least-once delivery means your listener **will** occasionally see the same record
twice (after a rebalance, retry, or restart). Make handlers safe to re-run:

- Upsert by a natural/business key, not blind insert.
- Track processed message ids (dedup table / cache) for non-idempotent side effects.
- Use conditional updates (`WHERE status = 'PENDING'`) so replays are no-ops.

## Acknowledgment modes

| Mode | Behavior | Use when |
|------|----------|----------|
| `manual` | You call `ack.acknowledge()` | Default for reliable processing |
| `manual_immediate` | Commit synchronously at once | Need offset committed before next poll |
| `batch` | Ack whole poll batch | Batch processing |
| `record` (auto) | Commit after each record returns | Simple, lower control |

## Batch consumption

```java
@KafkaListener(topics = "orders", batch = "true")
public void onBatch(List<OrderEvent> events, Acknowledgment ack) {
    bulkProcess(events);
    ack.acknowledge();
}
```

Higher throughput, but one bad record can fail the batch — pair with a batch-aware
error handler.

## Anti-patterns

- Acknowledging **before** processing → message loss on crash.
- Long blocking work in the listener → consumer misses `max.poll.interval.ms` →
  rebalance storm. Offload slow work or raise the interval deliberately.
- Non-idempotent side effects with no dedup → double-charges on redelivery.
