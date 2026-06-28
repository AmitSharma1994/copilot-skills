# Kafka Retry & Backoff

Retry **transient** failures (network blip, downstream 503) — never permanent ones
(validation error, deserialization failure). Always bound the attempts.

## Non-blocking retry (preferred): `@RetryableTopic`

Spring publishes failed records to auto-created retry topics
(`orders-retry-0`, `orders-retry-1`, …) and consumes them after the backoff delay,
so the **main partition is never blocked** while one record waits.

```java
@RetryableTopic(
    attempts = "4",                              // 1 original + 3 retries
    backoff = @Backoff(delay = 1000, multiplier = 2.0),  // 1s, 2s, 4s
    autoCreateTopics = "true",
    dltStrategy = DltStrategy.FAIL_ON_ERROR,
    exclude = { ValidationException.class,       // non-retryable → straight to DLT
                DeserializationException.class })
@KafkaListener(topics = "orders", groupId = "order-service")
public void onMessage(OrderEvent event) {
    process(event);   // throw to trigger retry
}

@DltHandler
public void onDlt(OrderEvent event,
                  @Header(KafkaHeaders.EXCEPTION_MESSAGE) String error) {
    log.error("Order {} exhausted retries → DLT: {}", event.orderId(), error);
}
```

## Blocking retry (simpler, lower throughput): in the error handler

`DefaultErrorHandler` retries on the **same** consumer thread, pausing the partition
between attempts. Fine for short, fast retries; avoid long backoffs (you stall the
partition). See [error-handler](./error-handler.md).

```java
// 3 retries, 1s fixed backoff, then recover (e.g., to DLQ)
var backOff = new FixedBackOff(1000L, 3L);
var handler = new DefaultErrorHandler(recoverer, backOff);
```

## Blocking vs. non-blocking

| | Blocking (`DefaultErrorHandler`) | Non-blocking (`@RetryableTopic`) |
|---|---|---|
| Partition during retry | **Paused** | Free (work continues) |
| Ordering | Preserved | **Lost** for retried records |
| Backoff length | Keep short | Can be long |
| Setup | Built-in | Auto-creates retry topics |

Choose non-blocking when throughput matters and strict ordering is not required;
choose blocking when ordering must be preserved and retries are fast.

## Classify before you retry

- **Retryable:** timeouts, `5xx`, broker not available, optimistic-lock conflict.
- **Non-retryable (fatal):** validation, deserialization, `4xx`, null/contract
  violations — retrying wastes time; route straight to the [DLQ](./dlq.md).

## Anti-patterns

- Unbounded retries → infinite poison-pill loop blocking the partition.
- Retrying deserialization/validation errors → guaranteed to fail every time.
- Long blocking backoff → `max.poll.interval.ms` breach → rebalance.
