# Requirements Gathering

Scope the problem before drawing a single box. Most bad designs come from skipping this.

## 1. Clarify Functional Requirements

Ask: *what must the system do?*

- List core user actions (e.g., "shorten a URL", "redirect", "view analytics").
- Separate **must-have** from **nice-to-have**.
- Define what is explicitly **out of scope**.

## 2. Clarify Non-Functional Requirements

Ask: *how well must it do it?*

| Attribute      | Question to ask                                  |
|----------------|--------------------------------------------------|
| Availability   | What uptime? 99.9% vs 99.99%?                     |
| Latency        | p99 target? (e.g., < 200 ms read)                |
| Consistency    | Strong, or is eventual OK?                        |
| Durability     | Can we ever lose data?                            |
| Scalability    | Expected users now and in 2 years?               |
| Security       | Auth, PII, compliance (GDPR, PCI)?               |

## 3. Back-of-the-Envelope Estimation

Turn assumptions into numbers — they drive every later decision.

```
Daily Active Users (DAU)      = 10,000,000
Requests per user per day     = 10
Total requests/day            = 100,000,000
Average QPS                   = 100M / 86,400 ≈ 1,160
Peak QPS (≈ 2–3× average)     ≈ 3,000

Read:Write ratio              = 100:1   (read-heavy → cache!)

Storage per record            = 1 KB
New records/day               = 1,000,000
Storage/day                   = 1 GB/day → ~365 GB/year
```

**Rules of thumb**

- Peak ≈ 2–3× average traffic.
- 1 day ≈ 86,400 seconds.
- Read-heavy → cache + read replicas. Write-heavy → sharding + queues.

## 4. Identify Constraints

- Budget / cost ceiling.
- Team size and operational maturity.
- Existing tech stack and cloud provider.
- Hard latency or regulatory limits.

## Output of This Stage

A short doc with: features list, NFR targets, QPS/storage estimates, and constraints.
This becomes the yardstick for evaluating every later trade-off.
