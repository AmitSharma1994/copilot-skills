---
description: "Scaffold a resilient Spring Kafka consumer (listener + DefaultErrorHandler + DLQ recoverer) from a topic name and event type. Use when adding a new Kafka consumer with retry and dead-letter routing."
name: "Scaffold Kafka Consumer"
argument-hint: "Topic and event type (e.g., \"topic: orders, event: OrderEvent\")"
agent: "agent"
---
Scaffold a production-grade Spring Kafka consumer for the topic and event type the
user provides. Follow the conventions in the
[kafka-messaging skill](../skills/kafka-messaging/SKILL.md) — read its
[consumer](../skills/kafka-messaging/references/consumer.md),
[error-handler](../skills/kafka-messaging/references/error-handler.md), and
[dlq](../skills/kafka-messaging/references/dlq.md) references before generating code.

If the user did not specify the topic name or event type, ask for them first. Then generate:

1. **Listener** — a `@KafkaListener` component with manual acknowledgment. Keep the
   handler idempotent (upsert by business key; no blind insert). Acknowledge only
   after successful processing.
2. **Error handler** — a `DefaultErrorHandler` `@Bean` with:
   - `ExponentialBackOffWithMaxRetries(3)`, initial 1s, multiplier 2.0, max 10s.
   - A `DeadLetterPublishingRecoverer` routing failures to `<topic>.DLT`.
   - `addNotRetryableExceptions(...)` for `ValidationException`, `DeserializationException`, `IllegalArgumentException`.
3. **DLQ monitor** — a `@KafkaListener` on `<topic>.DLT` that logs the failure headers
   and emits an alert hook (no automatic replay).
4. **Config note** — remind the user to set `enable-auto-commit: false`,
   `listener.ack-mode: manual`, and an `ErrorHandlingDeserializer` (link to the skill's
   [configuration](../skills/kafka-messaging/references/configuration.md) reference).

Match the existing package structure and naming conventions in the workspace. Do not
write tests in this prompt — point the user to the skill's
[integration-test](../skills/kafka-messaging/references/integration-test.md) reference.
