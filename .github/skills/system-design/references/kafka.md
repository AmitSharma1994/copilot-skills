# Kafka & Event Streaming

Apache Kafka is a distributed, durable, append-only log. Use it to **decouple**
producers from consumers, absorb traffic spikes, and build async pipelines.

## Core Concepts

| Concept          | Meaning                                                        |
|------------------|----------------------------------------------------------------|
| **Topic**        | Named stream of records                                        |
| **Partition**    | Ordered, append-only shard of a topic → unit of parallelism    |
| **Offset**       | Position of a record within a partition                        |
| **Producer**     | Writes records to topics                                       |
| **Consumer**     | Reads records; tracks its offset                               |
| **Consumer group** | Consumers sharing the load; one partition → one consumer in group |
| **Broker**       | A Kafka server; a cluster has many                             |
| **Replication**  | Partition copies across brokers for durability/HA              |

## Ordering & Parallelism

- Ordering is **guaranteed only within a partition**.
- To keep related events ordered, give them the **same partition key** (e.g., `userId`).
- More partitions = more parallel consumers, but weaker global ordering.

## When to Use Kafka

- **Event sourcing** — the log is the source of truth.
- **Log/metrics aggregation** — fan-in from many services.
- **Async pipelines** — decouple slow downstream work from request path.
- **Fan-out** — many consumers read the same stream independently.
- **Stream processing** — Kafka Streams / Flink for real-time transforms.

### When NOT to use it

- Simple request/response → use an API.
- Low-volume task queue → SQS/RabbitMQ may be simpler.
- You need per-message ack/visibility timeouts and DLQs out of the box → a queue fits better.

## Delivery Semantics

| Semantic         | Guarantee                          | Cost                          |
|------------------|------------------------------------|-------------------------------|
| At-most-once     | May lose messages                  | Fastest                       |
| At-least-once    | No loss, may duplicate (default)   | Consumers must be idempotent  |
| Exactly-once     | No loss, no dup (txns + idempotence)| More overhead, careful config |

> Practical default: **at-least-once + idempotent consumers** (dedupe by event id).

## Reliability Tips

- Set `acks=all` + `min.insync.replicas ≥ 2` for durable writes.
- Use a **dead-letter topic** for poison messages.
- Monitor **consumer lag** (the key health metric).
- Plan **retention** (time/size) — Kafka can replay history within the window.

## On AWS

- **Amazon MSK** (managed Kafka) or **MSK Serverless**.
- Alternatives: **Kinesis Data Streams** (AWS-native streaming), **SQS/SNS** (queues/pub-sub).

## Output of This Stage

Topics defined with partition keys and counts, consumer groups mapped to workloads,
delivery semantics chosen, and DLQ + lag monitoring planned.
