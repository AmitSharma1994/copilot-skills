# Redis Cache Invalidation

> "There are only two hard things in computer science: cache invalidation and naming
> things." Keep it boring: short TTLs + delete-on-write beats clever schemes.

## Invalidate at write time

After a successful DB write, **delete** the cached key (don't try to update it in place
unless you have the full new value):

```java
public void updateProduct(Product p) {
    repository.save(p);                       // 1. write source of truth
    redis.delete("product:" + p.id());        // 2. invalidate cache
}
```

**Why delete, not update?** Deleting is idempotent and avoids races where two writers
set different values. The next read re-populates from the DB (cache-aside).

## Order matters (write + invalidate races)

- **Update DB, then delete cache** is the common, simplest choice.
- A concurrent read between the two steps can briefly re-cache a stale value. Mitigate
  with short TTLs, or **delete-after-delay** (delete again a few hundred ms later) for
  hot keys.
- For stronger guarantees, drive invalidation off the DB change log (CDC / outbox)
  instead of inline app code.

## Namespacing for bulk invalidation

When one change affects many keys, version the namespace instead of scanning:

```
products:v3:42          # bump v3 -> v4 to invalidate the whole namespace at once
```

Store the current version in its own key; readers build keys with it. Old-version keys
age out via TTL. This avoids `KEYS`/`SCAN` sweeps.

## Cache penetration (missing keys)

Repeated lookups for non-existent ids bypass the cache and hammer the DB. Cache the
**negative** result briefly:

```java
if (fromDb == null) {
    redis.opsForValue().set(key, NULL_SENTINEL, Duration.ofSeconds(30));
}
```

(Or use a Bloom filter for high-cardinality penetration.)

## Anti-patterns

- Updating the cache with a partial value on write → corrupt entries.
- `KEYS products:*` to invalidate in production → O(N), blocks Redis.
- No negative caching → a flood of missing-id lookups becomes a DB DoS.
- Relying solely on TTL for correctness when writes must be reflected immediately.
