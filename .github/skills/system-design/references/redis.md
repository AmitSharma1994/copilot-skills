# Redis & Caching

Redis is an in-memory data store. Use it to **cut latency** and **offload the
database**, plus a toolbox of fast primitives.

## Caching Patterns

| Pattern         | How it works                                        | Trade-off                          |
|-----------------|-----------------------------------------------------|------------------------------------|
| **Cache-aside** | App checks cache; on miss, read DB and populate     | Simple, most common; first hit slow |
| **Write-through** | Write to cache and DB together                    | Consistent reads; slower writes     |
| **Write-behind** | Write to cache, async flush to DB                  | Fast writes; risk on crash          |
| **Read-through** | Cache library loads from DB on miss                 | Clean app code; needs cache layer   |

> Default to **cache-aside** for read-heavy workloads.

## The Hard Part: Invalidation

- **TTL** — expire keys after N seconds (simplest, allows staleness).
- **Explicit invalidation** — delete/update key on write.
- **Versioned keys** — bump a version to bulk-invalidate.
- Beware **stampede** (many misses at once) → use locks, jittered TTLs, or
  request coalescing.

## Beyond Caching

| Use case             | How Redis helps                                  |
|----------------------|--------------------------------------------------|
| Sessions             | Central store → stateless app servers            |
| Rate limiting        | `INCR` + `EXPIRE` counters per user/IP           |
| Leaderboards         | Sorted sets (`ZADD`/`ZRANGE`)                    |
| Distributed locks    | `SET key val NX PX ttl` (or Redlock)             |
| Pub/Sub              | Lightweight real-time messaging                  |
| Queues               | Lists or Redis Streams                           |
| Geospatial           | `GEOADD`/`GEOSEARCH`                              |

## Eviction Policies

When memory is full, Redis evicts by policy:

- `allkeys-lru` — evict least-recently-used (good general cache default).
- `volatile-lru` — only keys with a TTL.
- `allkeys-lfu` — least-frequently-used.
- `noeviction` — reject writes (use when Redis is the system of record).

## High Availability & Scale

- **Replication** — primary + replicas for read scaling and failover.
- **Redis Sentinel** — automatic failover for HA.
- **Redis Cluster** — sharding across nodes (16,384 hash slots) for horizontal scale.
- Persistence: **RDB** (snapshots) and/or **AOF** (append log) for durability.

## On AWS

- **Amazon ElastiCache for Redis** or **MemoryDB** (durable, multi-AZ).

## Pitfalls

- Don't cache everything — cache hot, expensive, read-heavy data.
- Watch for **stale data** and define acceptable staleness up front.
- Big keys / hot keys can bottleneck a single shard.

## Output of This Stage

Chosen caching pattern, key naming + TTL strategy, invalidation rules, and the HA
topology (replicas / cluster).
