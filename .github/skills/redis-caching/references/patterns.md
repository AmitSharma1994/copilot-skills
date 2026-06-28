# Redis Data-Structure Patterns

Redis is more than a cache. Each pattern maps to a data structure and a small command set.

## Rate limiting

**Fixed window** — increment a per-window key with a TTL:

```java
String key = "ratelimit:" + userId + ":" + currentMinute();
Long count = redis.opsForValue().increment(key);
if (count == 1) redis.expire(key, Duration.ofMinutes(1)); // set TTL on first hit
if (count > LIMIT) reject();
```

Simple but allows bursts at window edges. For smoother limiting use a **sliding window**
(sorted set of timestamps) or a **token bucket** (Lua script for atomicity).

## Distributed lock

Acquire with `SET key token NX PX ttl`; the **token** proves ownership so you only
release your own lock:

```java
String token = UUID.randomUUID().toString();
boolean locked = Boolean.TRUE.equals(
    redis.opsForValue().setIfAbsent("lock:order:" + id, token, Duration.ofSeconds(10)));

// release safely with a Lua compare-and-delete (atomic):
// if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end
```

- **Always set a TTL** so a crashed holder auto-releases.
- **Never delete blindly** — check the token (the Lua CAS above) or you may release
  someone else's lock.
- For multi-node correctness guarantees, use **Redlock**, but understand its trade-offs;
  for most apps a single-instance lock with TTL is enough.

## Session store

Hash per session, with a sliding TTL refreshed on access:

```java
String key = "session:" + sessionId;
redis.opsForHash().putAll(key, sessionFields);
redis.expire(key, Duration.ofMinutes(30)); // refresh on each request
```

Fast, shared across app instances, and auto-expiring.

## Leaderboard / ranking

Sorted set (`ZADD` / `ZREVRANGE`) keeps scores ordered for free:

```java
redis.opsForZSet().add("leaderboard:weekly", playerId, score);
Set<String> top10 = redis.opsForZSet().reverseRange("leaderboard:weekly", 0, 9);
Long rank = redis.opsForZSet().reverseRank("leaderboard:weekly", playerId);
```

## Pub/Sub

Lightweight fan-out for ephemeral messages (cache-invalidation signals, presence):

```java
redis.convertAndSend("cache-invalidation", "product:42");
```

Fire-and-forget — no persistence or delivery guarantee. For durable streams use Redis
Streams or Kafka (see the [kafka-messaging skill](../../kafka-messaging/SKILL.md)).

## Anti-patterns

- Rate-limit key with no TTL → counter never resets.
- Releasing a lock without an ownership token → releasing another client's lock.
- Pub/Sub for messages that must not be lost → use Streams/Kafka instead.
- Sorted set with unbounded membership → set a retention/trim policy.
