# Redis TTL & Eviction

A cache is not the source of truth. Bound it with TTLs and an eviction policy.

## Always set a TTL

```java
redis.opsForValue().set("product:42", product, Duration.ofMinutes(10));
```

- **No TTL = a leak.** Keys without expiry accumulate until they evict something useful
  or fill memory.
- **Match TTL to volatility:** seconds for fast-changing data, hours for reference data.
- **Add jitter** so many keys don't expire at the same instant (see [stampede](./stampede.md)).

```java
long base = 600, jitter = ThreadLocalRandom.current().nextLong(60);
redis.opsForValue().set(key, value, Duration.ofSeconds(base + jitter));
```

## Eviction policies (`maxmemory-policy`)

Set `maxmemory` and a policy so Redis sheds load predictably under pressure.

| Policy | Evicts | Use when |
|--------|--------|----------|
| `noeviction` | nothing (writes error) | Redis is a datastore, not a cache |
| `allkeys-lru` | least-recently-used, any key | **General cache default** |
| `allkeys-lfu` | least-frequently-used, any key | Skewed/hot-key workloads |
| `volatile-lru` | LRU among keys **with a TTL** | Mixed cache + persistent keys |
| `volatile-ttl` | shortest remaining TTL first | Prioritize keeping fresh data |

- **`allkeys-lru`** is the safe default for a pure cache.
- **`volatile-*`** only evicts keys that have a TTL — useless if you forget to set TTLs.
- **`allkeys-lfu`** beats LRU when a small hot set dominates access.

## Keyspace naming

Use a stable, namespaced convention so keys are debuggable and bulk-invalidatable:

```
product:42            # entity:id
product:42:reviews    # entity:id:relation
user:7:session        # entity:id:field
ratelimit:ip:1.2.3.4  # feature:dimension:value
```

Avoid `KEYS pattern*` in production (O(N), blocks the server) — use `SCAN`, or design
keys so you can delete by exact name or a versioned namespace (see [invalidation](./invalidation.md)).

## Anti-patterns

- Keys with no TTL in a cache → silent memory growth, stale data.
- `noeviction` on a cache → writes start failing when memory fills.
- `volatile-lru` while most keys have no TTL → little is evictable, OOM risk.
