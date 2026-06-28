---
description: "Use when writing or editing Spring Kafka producers (KafkaTemplate classes). Enforces partition keys, async result handling, idempotent delivery, and outbox conventions."
name: "Kafka Producer Conventions"
applyTo: "**/*Producer.java"
---
# Kafka Producer Conventions

Apply these rules to every Spring Kafka producer. Full rationale and code lives in the
[kafka-messaging skill](../skills/kafka-messaging/SKILL.md).

- **Always set a partition key.** Use a stable business id (`orderId`, `userId`) so
  related events keep per-key ordering. Pick a high-cardinality key to avoid partition
  hotspots; only go keyless when ordering truly doesn't matter.
- **Never fire-and-forget on a critical path.** Handle the `CompletableFuture` from
  `send(...)` via `whenComplete(...)` — log success metadata and surface failures
  (rethrow, store in an outbox, or alert).
- **Reliable delivery settings.** Pair the producer with `acks=all` and
  `enable.idempotence=true` so retries don't duplicate or lose records.
- **No dual-writes.** Don't treat a DB commit and a Kafka send as one atomic unit. Use
  the **transactional outbox** pattern when an event must be consistent with a DB change.
- **Headers for correlation.** Attach correlation/tracing ids via a `ProducerRecord`
  rather than stuffing them into the payload.

See the skill's [producer](../skills/kafka-messaging/references/producer.md) and
[configuration](../skills/kafka-messaging/references/configuration.md) references for examples.
