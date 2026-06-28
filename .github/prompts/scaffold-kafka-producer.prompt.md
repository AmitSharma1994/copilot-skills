---
description: "Scaffold a resilient Spring Kafka producer (KafkaTemplate component with partition key + async result handling) from a topic name and event type. Use when adding a new Kafka producer with idempotent delivery."
name: "Scaffold Kafka Producer"
argument-hint: "Topic and event type (e.g., \"topic: orders, event: OrderEvent\")"
agent: "agent"
---
Scaffold a production-grade Spring Kafka producer for the topic and event type the
user provides. Follow the conventions in the
[kafka-messaging skill](../skills/kafka-messaging/SKILL.md) — read its
[producer](../skills/kafka-messaging/references/producer.md) and
[configuration](../skills/kafka-messaging/references/configuration.md) references
before generating code.

If the user did not specify the topic name or event type, ask for them first. Then generate:

1. **Producer component** — a `@Service` wrapping `KafkaTemplate<String, EventType>`
   that:
   - Sends with an explicit **partition key** (a stable business id such as `orderId`)
     to preserve per-key ordering.
   - Handles the async result via `whenComplete(...)` — log success metadata
     (topic/partition/offset) and surface failures (never fire-and-forget on a
     critical path).
   - Optionally attaches correlation/tracing headers via a `ProducerRecord`.
2. **Config note** — remind the user to enable reliable delivery in `application.yml`:
   `acks=all` and `enable.idempotence=true` (link to the skill's
   [configuration](../skills/kafka-messaging/references/configuration.md) reference).
3. **Atomicity note** — if the producer publishes alongside a DB write, recommend the
   **transactional outbox** pattern instead of a dual-write (see the producer reference).

Match the existing package structure and naming conventions in the workspace. Do not
write tests in this prompt — point the user to the skill's
[integration-test](../skills/kafka-messaging/references/integration-test.md) reference.
