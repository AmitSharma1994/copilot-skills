---
description: "Use when writing or editing Redis cache code (cache services, @Cacheable methods, cache wrappers). Enforces TTLs, cache-aside, write-time invalidation, stampede protection, and safe keyspace naming."
name: "Redis Caching Conventions"
applyTo: ["**/*Cache*.java", "**/*CacheService*.java"]
---
# Redis Caching Conventions

Apply these rules to every Redis cache interaction. Full rationale and code lives in the
[redis-caching skill](../skills/redis-caching/SKILL.md).

- **Every key gets a TTL.** Never write an unbounded cache key — a missing TTL is a
  memory leak and a source of permanent stale data. Add jitter to spread expiries.
- **Cache-aside by default.** Read: check cache → on miss, load from DB → populate with
  a TTL. Justify write-through/write-behind explicitly when you deviate.
- **Invalidate at write time.** After a successful DB write, **delete** the key (don't
  update in place unless you have the full new value). Deletion is idempotent and
  race-safe; the next read re-populates.
- **Protect hot keys from stampedes.** Use single-flight locking, TTL jitter, or early
  refresh so a hot-key expiry doesn't trigger a thundering herd against the DB.
- **Cache negative results briefly.** Short-TTL a null/not-found sentinel to prevent
  cache penetration from missing-id floods.
- **Safe keyspace naming.** Use `entity:id:field` namespacing; never run `KEYS pattern*`
  in production (O(N), blocks Redis) — use `SCAN` or versioned namespaces for bulk busts.

See the skill's [strategies](../skills/redis-caching/references/strategies.md),
[ttl-eviction](../skills/redis-caching/references/ttl-eviction.md),
[invalidation](../skills/redis-caching/references/invalidation.md), and
[stampede](../skills/redis-caching/references/stampede.md) references for examples.
