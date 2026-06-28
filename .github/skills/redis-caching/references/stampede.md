# Redis Stampede / Thundering-Herd Protection

When a hot key expires, many concurrent requests miss at once and all hit the database
— a **cache stampede**. Three defenses, often combined.

## 1. TTL jitter (cheapest)

Don't let many keys expire simultaneously. Add randomness to every TTL:

```java
long ttl = 600 + ThreadLocalRandom.current().nextLong(120); // 600–720s
redis.opsForValue().set(key, value, Duration.ofSeconds(ttl));
```

Spreads expiries so misses don't synchronize.

## 2. Single-flight lock (one loader)

On a miss, only the first caller recomputes; others wait briefly and re-read.

```java
public Product get(String id) {
    String key = "product:" + id;
    Product cached = redis.opsForValue().get(key);
    if (cached != null) return cached;

    String lockKey = "lock:" + key;
    boolean gotLock = Boolean.TRUE.equals(
        redis.opsForValue().setIfAbsent(lockKey, "1", Duration.ofSeconds(5)));

    if (gotLock) {
        try {
            Product fresh = repository.findById(id).orElseThrow();
            redis.opsForValue().set(key, fresh, Duration.ofMinutes(10));
            return fresh;
        } finally {
            redis.delete(lockKey);
        }
    }
    // didn't get the lock: brief backoff then re-read the (now warm) cache
    sleep(50);
    Product retry = redis.opsForValue().get(key);
    return retry != null ? retry : repository.findById(id).orElseThrow();
}
```

The lock **must** have a TTL so a crashed loader can't block forever (see
[distributed locks](./patterns.md)).

## 3. Early recomputation (probabilistic / refresh-ahead)

Refresh a hot key *before* it expires so it's never cold. Either:

- **Refresh-ahead:** a background job re-loads keys nearing expiry, or
- **Probabilistic early expiration (XFetch):** as a key approaches its TTL, each reader
  has a small, rising chance to recompute early — one reader refreshes, the rest keep
  serving the cached value.

## Cache penetration vs. stampede

- **Stampede:** a *present* hot key expires → many recomputes. Fix: jitter / lock / early refresh.
- **Penetration:** a *missing* key is queried repeatedly → DB hammered. Fix: negative
  caching / Bloom filter (see [invalidation](./invalidation.md)).

## Anti-patterns

- Identical fixed TTLs on a large key set → synchronized expiry storms.
- Locks without a TTL → a dead loader deadlocks all readers.
- Recomputing on every miss with no coordination on a hot key → DB overload.
