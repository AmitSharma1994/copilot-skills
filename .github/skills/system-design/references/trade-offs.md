# Trade-offs & Decision Records

Every design decision costs something. Senior design is about choosing **which**
cost to pay and saying so explicitly.

## CAP Theorem

In a network **partition**, you must choose:

- **CP** — Consistency over Availability (reject/err to stay correct). e.g., banking.
- **AP** — Availability over Consistency (serve possibly stale data). e.g., social feed.

> Partitions are inevitable at scale, so the real choice is **C vs. A under partition**.
> Without a partition, you can have both.

## Common Trade-off Axes

| Choose more of...   | And you give up...        | Example                                  |
|---------------------|---------------------------|------------------------------------------|
| Consistency         | Latency / availability    | Synchronous replication                  |
| Low latency         | Freshness / consistency   | Caching, eventual reads                  |
| Scalability         | Simplicity                | Sharding, microservices                  |
| Availability        | Cost                      | Multi-AZ/region redundancy               |
| Flexibility         | Performance               | GraphQL, schema-less stores              |
| Strong durability   | Write throughput          | `acks=all`, fsync, write-through cache   |
| Normalization       | Read speed                | Denormalize for hot read paths           |

## Consistency Models

- **Strong** — every read sees the latest write (costly, lower availability).
- **Eventual** — replicas converge over time (high availability, may read stale).
- **Causal / read-your-writes** — useful middle grounds for UX.

## SQL vs. NoSQL (decision)

- Relations + transactions + moderate scale → **SQL**.
- Massive scale + simple access + flexible schema → **NoSQL**.
- Often: **both** (polyglot persistence).

## Sync vs. Async

- **Sync (API)** — simple, immediate result, tighter coupling, cascading failure risk.
- **Async (Kafka/queue)** — decoupled, resilient to spikes, but eventual and harder to trace.

## Monolith vs. Microservices

- Monolith: simpler ops, faster start, coarse scaling.
- Microservices: independent scale/deploy, but distributed-systems complexity.
- Start simple; split when a boundary earns it.

## Build vs. Buy / Managed vs. Self-hosted

- Managed (RDS, MSK, ElastiCache, EKS) → less ops, more cost, less control.
- Self-hosted → more control and possibly cheaper, but you own the pager.

## Writing a Decision Record (ADR)

Keep a short record per significant choice:

```
# ADR-001: Use DynamoDB for the session store

## Context
Read-heavy, key-based access; need single-digit-ms latency at 10k QPS.

## Decision
Use DynamoDB with on-demand capacity.

## Alternatives considered
- Postgres: strong consistency but extra ops for this scale.
- Redis only: fast but durability concerns for sessions.

## Consequences
+ Scales transparently, low ops.
- Eventually consistent reads by default; vendor lock-in.
```

## Output of This Stage

For each major component: the chosen option, the alternatives, the cost accepted,
and a one-line justification — ideally captured as ADRs.
