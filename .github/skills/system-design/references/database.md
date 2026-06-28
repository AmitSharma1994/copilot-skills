# Database Selection & Modeling

Choose storage by **access pattern**, not familiarity. Large systems are usually
**polyglot** — different stores for different jobs.

## SQL vs. NoSQL

| Dimension       | SQL (RDBMS)                   | NoSQL                              |
|-----------------|-------------------------------|------------------------------------|
| Schema          | Fixed, enforced               | Flexible / schema-less             |
| Joins           | First-class                   | Limited / app-side                 |
| Consistency     | Strong (ACID)                 | Tunable / eventual (BASE)          |
| Scaling         | Vertical + read replicas      | Horizontal (built-in sharding)     |
| Best for        | Transactions, relations       | Massive scale, simple access       |

## Picking by Need

| Need                              | Type            | Examples                  |
|-----------------------------------|-----------------|---------------------------|
| ACID transactions, relations      | Relational      | PostgreSQL, MySQL         |
| Huge write throughput             | Wide-column     | Cassandra, ScyllaDB       |
| Flexible documents                | Document        | MongoDB, DynamoDB         |
| Fast key lookups                  | Key-value       | Redis, DynamoDB           |
| Full-text / search               | Search          | Elasticsearch, OpenSearch |
| Relationships / graphs            | Graph           | Neo4j                     |
| Time series / metrics             | Time-series     | InfluxDB, TimescaleDB     |
| Blobs / files                     | Object storage  | S3                        |

## Data Modeling Tips

- **SQL:** normalize first, denormalize only for proven read hot paths.
- **NoSQL:** model around queries — design tables/keys for how you read.
- Pick a **partition key** with high cardinality and even distribution to avoid hot partitions.
- Add **indexes** for frequent query predicates; each index slows writes.

## Consistency & Transactions

- **ACID** — Atomicity, Consistency, Isolation, Durability (RDBMS default).
- **BASE** — Basically Available, Soft state, Eventual consistency (many NoSQL).
- Need cross-service consistency? Prefer the **Saga pattern** (choreography or
  orchestration) over distributed 2-phase commit.

## Scaling the Data Tier

- **Read replicas** — scale reads, provide HA failover (replication lag = eventual reads).
- **Sharding/partitioning** — scale writes by key range, hash, or geography.
- **Connection pooling** — protect the DB from connection storms.
- **CDC (change data capture)** — stream DB changes (e.g., Debezium → Kafka).

## Output of This Stage

A chosen primary store per service, key schema/keys sketched, and the indexing,
replication, and sharding plan noted.
