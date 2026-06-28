# Architecture Patterns

Translate requirements into components and the flow between them.

## Baseline Request Flow

```
Client → DNS → CDN → Load Balancer → API Gateway → Service(s) → Cache → Database
                                              │
                                              └──→ Message Queue/Stream → Workers
```

## Monolith vs. Microservices

| Aspect        | Monolith                        | Microservices                       |
|---------------|---------------------------------|-------------------------------------|
| Start cost    | Low — one deployable            | High — infra, networking            |
| Scaling       | Scale whole app                 | Scale services independently        |
| Team          | Best for small teams            | Best for many autonomous teams      |
| Failure       | One process                     | Isolated, but distributed-systems pain |
| When to use   | New product, unclear domain     | Proven scale + org boundaries       |

> Default to a **modular monolith** first; split into services when a boundary
> proves itself (independent scaling, deploy cadence, or team ownership).

## Common Patterns

- **API Gateway** — single entry point: routing, auth, rate limiting, aggregation.
- **Load Balancer** — distribute traffic (L4 TCP or L7 HTTP); enables HA.
- **Stateless services** — store no session locally → horizontally scalable.
- **CQRS** — separate read and write models when their loads diverge.
- **Event-driven** — services react to events (see Kafka reference) for decoupling.
- **Backend-for-Frontend (BFF)** — tailored API per client type (web, mobile).

## Designing Service Boundaries

- Group by **business capability**, not technical layer.
- Each service owns its **own data** (no shared database).
- Communicate via **APIs** (sync) or **events** (async).
- Keep chatty calls inside a boundary; avoid distributed transactions.

## Reliability Building Blocks

- **Redundancy** — no single point of failure; N+1 instances across AZs.
- **Health checks + auto-restart** — let the orchestrator heal.
- **Timeouts, retries (with backoff), circuit breakers** — contain failures.
- **Graceful degradation** — serve stale cache or reduced features over a hard error.
- **Idempotency** — safe retries for writes (idempotency keys).

## Output of This Stage

A high-level diagram with labeled components, sync vs. async edges, and the data
stores each service owns.
