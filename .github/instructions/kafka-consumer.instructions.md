---
description: "Use when writing or editing Spring Kafka consumers (@KafkaListener classes). Enforces manual-ack, idempotency, bounded retry, and DLQ routing conventions."
name: "Kafka Consumer Conventions"
applyTo: "**/*Consumer.java"
---
# Kafka Consumer Conventions

Apply these rules to every Spring Kafka consumer. Full rationale and code lives in the
[kafka-messaging skill](../skills/kafka-messaging/SKILL.md).

- **Manual acknowledgment only.** Use `Acknowledgment` and call `ack.acknowledge()`
  *after* processing succeeds. Never rely on auto-commit for reliable consumers
  (`enable-auto-commit: false`, `ack-mode: manual`).
- **Idempotent handlers.** At-least-once delivery means redelivery happens. Upsert by
  business key or dedup by message id — never blind insert with non-idempotent side effects.
- **Keep listeners fast.** Offload slow/blocking work; exceeding `max.poll.interval.ms`
  triggers a rebalance. Don't add long blocking backoffs on the consumer thread.
- **Bounded retry, transient only.** Retry timeouts/`5xx` with backoff; classify
  validation/deserialization/`4xx` as non-retryable and route them straight to the DLQ.
- **Always wire a DLQ.** Exhausted/poison messages go to `<topic>.DLT` via a
  `DeadLetterPublishingRecoverer`; preserve the original payload + failure headers.
- **No silent catches.** Don't swallow exceptions in a generic `catch (Exception)` —
  let the configured `DefaultErrorHandler` decide retry vs. DLQ.

See the skill's [consumer](../skills/kafka-messaging/references/consumer.md),
[retry](../skills/kafka-messaging/references/retry.md),
[error-handler](../skills/kafka-messaging/references/error-handler.md), and
[dlq](../skills/kafka-messaging/references/dlq.md) references for examples.
