# Kafka Dead-Letter Queue (DLQ)

A DLQ (dead-letter topic, conventionally `<topic>.DLT`) holds messages that could not
be processed after retries. It isolates poison messages so one bad record never
blocks the partition — and preserves them for inspection and replay.

## Publishing to the DLQ

The `DeadLetterPublishingRecoverer` (wired in the [error handler](./error-handler.md))
forwards the original record plus rich failure headers:

```java
var recoverer = new DeadLetterPublishingRecoverer(template,
    (record, ex) -> new TopicPartition(record.topic() + ".DLT", record.partition()));
```

It automatically adds headers including:

| Header | Meaning |
|--------|---------|
| `kafka_dlt-original-topic` | Source topic |
| `kafka_dlt-original-partition` | Source partition |
| `kafka_dlt-original-offset` | Source offset |
| `kafka_dlt-exception-fqcn` | Failure exception class |
| `kafka_dlt-exception-message` | Failure message |
| `kafka_dlt-exception-stacktrace` | Stack trace |

The **original key and payload are preserved**, which is what makes replay possible.

## Consuming / monitoring the DLQ

```java
@KafkaListener(topics = "orders.DLT", groupId = "order-dlq-monitor")
public void onDeadLetter(
        ConsumerRecord<String, byte[]> record,
        @Header(KafkaHeaders.DLT_ORIGINAL_TOPIC) String originalTopic,
        @Header(KafkaHeaders.DLT_EXCEPTION_MESSAGE) String error) {

    log.error("DLQ message from {} failed: {}", originalTopic, error);
    alerting.notify(originalTopic, record.key(), error);
    // persist for triage; do NOT auto-retry blindly
}
```

## Replay strategy

1. **Triage** — inspect the failure header; fix the root cause (bug, schema, downstream).
2. **Replay** — republish DLQ records back to the original topic, ideally with a tool
   or a guarded admin endpoint, not an automatic loop.
3. **Idempotency required** — replays cause redelivery; consumer logic must be
   idempotent (see [consumer](./consumer.md)).

## Design notes

- **One DLQ per source topic** (`orders` → `orders.DLT`) keeps triage clean.
- **Set retention generously** (e.g., 7–14 days) so you have time to react.
- **Alert on DLQ writes** — a message arriving here is an incident signal, not noise.
- Don't auto-drain the DLQ back into the main topic without fixing the cause — you'll
  just recreate the failure.

## Anti-patterns

- Silently discarding failed messages instead of dead-lettering → unexplained loss.
- A single shared DLQ for many topics → ambiguous origin, hard replay.
- Auto-replaying without root-cause fix → infinite failure cycle.
