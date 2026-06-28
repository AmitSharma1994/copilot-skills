# Kafka Error Handler

Centralize consumer failure policy in a `DefaultErrorHandler`: how many times to
retry, which exceptions are fatal, and where exhausted records go.

## Wiring the handler + DLQ recoverer

```java
@Bean
public DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> template) {

    // Recoverer: publish failed record to "<original-topic>.DLT" on same partition
    var recoverer = new DeadLetterPublishingRecoverer(template,
        (record, ex) -> new TopicPartition(record.topic() + ".DLT", record.partition()));

    // Retry 3x with exponential backoff, then hand to the recoverer
    var backOff = new ExponentialBackOffWithMaxRetries(3);
    backOff.setInitialInterval(1000L);
    backOff.setMultiplier(2.0);
    backOff.setMaxInterval(10_000L);

    var handler = new DefaultErrorHandler(recoverer, backOff);

    // Never retry these — straight to DLQ on first failure
    handler.addNotRetryableExceptions(
        ValidationException.class,
        DeserializationException.class,
        IllegalArgumentException.class);

    return handler;
}
```

Register it on the container factory:

```java
factory.setCommonErrorHandler(errorHandler);
```

## Retryable vs. non-retryable

| Classification | Examples | Handler behavior |
|----------------|----------|------------------|
| Non-retryable (fatal) | validation, deserialization, `4xx`, NPE | DLQ immediately, no retry |
| Retryable (transient) | timeout, `5xx`, broker unavailable | backoff + retry, then DLQ |

- `addNotRetryableExceptions(...)` — these skip retries entirely.
- `addRetryableExceptions(...)` — opt-in allowlist (everything else becomes fatal).
- The cause chain is inspected, so wrapped exceptions are classified correctly.

## Deserialization errors

A malformed payload can never succeed, so it must not be retried. Use
`ErrorHandlingDeserializer` (see [configuration](./configuration.md)) so the bad
record surfaces here as a `DeserializationException` and goes straight to the DLQ —
this is what prevents an infinite poison-pill loop.

## Observability

```java
handler.setRetryListeners((record, ex, attempt) ->
    log.warn("Retry {} for {}-{}@{}: {}",
        attempt, record.topic(), record.partition(), record.offset(), ex.getMessage()));
```

Emit a metric/alert when a record lands in the DLQ — that is an actionable signal.

## Anti-patterns

- One generic `catch (Exception)` that swallows everything → silent data loss.
- Retrying fatal errors → wasted cycles, delayed DLQ routing.
- No DLQ recoverer → exhausted records are dropped or block the partition.
