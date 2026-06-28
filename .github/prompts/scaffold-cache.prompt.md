---
description: "Scaffold a cache-aside Redis layer (read-through lookup + write-time invalidation + TTL) for an entity. Use when adding caching in front of a database lookup or expensive computation."
name: "Scaffold Redis Cache"
argument-hint: "Entity and key (e.g., \"entity: Product, key: product:{id}, ttl: 10m\")"
agent: "agent"
---
Scaffold a cache-aside Redis layer for the entity the user provides. Follow the
conventions in the [redis-caching skill](../skills/redis-caching/SKILL.md) — read its
[strategies](../skills/redis-caching/references/strategies.md),
[ttl-eviction](../skills/redis-caching/references/ttl-eviction.md), and
[invalidation](../skills/redis-caching/references/invalidation.md) references before
generating code.

If the user did not specify the entity, key pattern, or TTL, ask for them first. Then generate:

1. **Read path (cache-aside)** — check the cache by key → on miss, load from the
   repository → populate the key **with a TTL** (apply jitter) → return. Use a clear
   `entity:id` keyspace name.
2. **Write/invalidate path** — after a successful repository write, **delete** the cache
   key (don't update in place). Keep deletion idempotent.
3. **Negative caching** — short-TTL a not-found sentinel so repeated missing-id lookups
   don't penetrate to the DB.
4. **Stampede note** — if the key is hot, recommend single-flight locking or early
   refresh and link the user to the skill's
   [stampede](../skills/redis-caching/references/stampede.md) reference.
5. **Config note** — remind the user to set `maxmemory` + an eviction policy
   (`allkeys-lru` default) per the
   [ttl-eviction](../skills/redis-caching/references/ttl-eviction.md) reference.

Match the existing package structure, client (Lettuce/Jedis or `RedisTemplate`), and
naming conventions in the workspace. Prefer `@Cacheable`/`@CacheEvict` if the project
already uses Spring's cache abstraction; otherwise use explicit `RedisTemplate` calls.
