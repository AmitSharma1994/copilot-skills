# Redis Caching Strategies

Pick how reads and writes move through the cache. **Cache-aside is the default.**

## Cache-aside (lazy loading) — default

The application owns the cache. Read: check cache → on miss, load from DB → populate cache.

```java
public Product getProduct(String id) {
    String key = "product:" + id;
    Product cached = redis.opsForValue().get(key);
    if (cached != null) {
        return cached;                       // hit
    }
    Product fromDb = repository.findById(id) // miss
        .orElseThrow();
    redis.opsForValue().set(key, fromDb, Duration.ofMinutes(10)); // populate + TTL
    return fromDb;
}
```

- **Pros:** only requested data is cached; cache failure ≠ DB failure.
- **Cons:** first read is a miss (cold); risk of stale data until TTL/invalidation.
- **On write:** update the DB, then **invalidate** the key (see [invalidation](./invalidation.md)).

## Write-through

Writes go through the cache, which synchronously writes to the DB. Cache stays warm
and consistent with the DB at write time.

- **Pros:** reads after a write are always warm; cache rarely stale.
- **Cons:** every write pays cache + DB latency; caches data that may never be read.

## Write-behind (write-back)

Writes hit the cache and are flushed to the DB asynchronously.

- **Pros:** lowest write latency; absorbs write bursts.
- **Cons:** **risk of data loss** if Redis dies before flush; added complexity. Use
  only when you can tolerate eventual durability.

## Read-through

A cache library (not the app) loads from the DB on miss. Same trade-offs as
cache-aside but the loading logic lives in the cache layer (e.g., Spring `@Cacheable`).

```java
@Cacheable(value = "products", key = "#id")
public Product getProduct(String id) {
    return repository.findById(id).orElseThrow();
}
```

## Choosing

| Need | Strategy |
|------|----------|
| General read-heavy lookups | Cache-aside |
| Reads must be warm right after writes | Write-through |
| Write-heavy, latency-critical, loss-tolerant | Write-behind |
| Framework-managed caching | Read-through (`@Cacheable`) |

## Anti-patterns

- Caching with no TTL and no invalidation → permanent stale data.
- Write-behind for data you can't afford to lose.
- Caching everything (write-through) regardless of read frequency → wasted memory.
