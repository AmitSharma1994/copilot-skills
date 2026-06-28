# Scaling Strategies

Scale the **bottleneck**, after you measure it. Premature scaling adds cost and
complexity without benefit.

## Vertical vs. Horizontal

| Vertical (scale up)              | Horizontal (scale out)             |
|----------------------------------|------------------------------------|
| Bigger machine (CPU/RAM)         | More machines                      |
| Simple, no code changes          | Needs statelessness + LB           |
| Hard ceiling, single point fail  | Near-linear, fault tolerant        |
| Good early / for DBs             | Default for app tier at scale      |

## Load Balancing

- **L4** (TCP) — fast, connection-level. **L7** (HTTP) — routes by path/header.
- Algorithms: round-robin, least-connections, IP-hash (sticky).
- Health checks remove unhealthy instances automatically.

## Make Services Stateless

- Store session/state in **Redis** or a DB, not local memory.
- Any instance can serve any request → scale by adding instances behind the LB.

## Database Scaling

- **Read replicas** — fan out reads; primary takes writes.
- **Sharding** — split data across nodes by hash/range/geo for write scale.
- **Caching** — Redis in front of the DB removes most read load (see redis.md).

## Caching Layers (top to bottom)

1. **Browser / client cache**
2. **CDN** (CloudFront) for static + edge content
3. **Application cache** (Redis/Memcached)
4. **Database query cache / materialized views**

## Asynchronous Processing

- Offload slow work (emails, image processing, analytics) to **queues/streams**.
- Smooths spikes: producers enqueue fast; workers drain at their own pace.
- See [Kafka](./kafka.md) for streaming pipelines.

## Auto-Scaling

- Scale on metrics: CPU, memory, QPS, queue depth.
- Kubernetes **HPA** (pods) and cluster autoscaler (nodes) — see [kubernetes.md](./kubernetes.md).
- Always set **min** and **max** bounds; scale up fast, down slow.

## Avoiding Bottlenecks

- Find the single busiest resource (DB, hot partition, lock, downstream API).
- Add: cache, replica, shard, queue, or backpressure as appropriate.
- Re-measure — scaling shifts the bottleneck elsewhere.

## Output of This Stage

A plan stating: which tier scales how (vertical/horizontal), the LB strategy,
replication/sharding choices, cache layers, and async offload points.
