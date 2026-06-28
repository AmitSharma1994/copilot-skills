# AWS Deployment

Map the architecture onto managed AWS services. Prefer managed services to reduce
operational load; drop to lower-level compute only when you need the control.

## Service Cheat Sheet by Layer

| Layer            | AWS service(s)                                   |
|------------------|--------------------------------------------------|
| DNS              | Route 53                                         |
| CDN / edge       | CloudFront                                        |
| Load balancing   | ALB (L7) / NLB (L4)                               |
| Compute          | EC2, ECS/Fargate, **EKS** (Kubernetes), Lambda   |
| Relational DB    | RDS (Postgres/MySQL), Aurora                      |
| NoSQL            | DynamoDB                                          |
| Cache            | ElastiCache (Redis), MemoryDB                     |
| Object storage   | S3                                                |
| Messaging/stream | SQS, SNS, **MSK** (Kafka), Kinesis               |
| Search           | OpenSearch                                        |
| Secrets/config   | Secrets Manager, SSM Parameter Store             |
| Auth             | Cognito, IAM                                      |
| Observability    | CloudWatch, X-Ray                                |
| IaC              | CloudFormation, CDK, or Terraform                |

## Choosing Compute

| Option        | Use when                                              |
|---------------|-------------------------------------------------------|
| **Lambda**    | Event-driven, spiky, short tasks; minimal ops         |
| **Fargate**   | Containers without managing servers                   |
| **EKS**       | Kubernetes workloads, portability, complex orchestration |
| **EC2**       | Full control, special hardware, legacy                |

## Reliability on AWS

- Deploy across **≥ 2 Availability Zones** (Multi-AZ) for HA.
- Use **Auto Scaling Groups** / service autoscaling on real metrics.
- **RDS Multi-AZ** for failover; read replicas for read scale.
- **S3** for durable object storage (11 nines durability).
- Health checks at the ALB; unhealthy targets are drained automatically.

## Security & Cost

- **Least-privilege IAM** roles per service; no long-lived keys in code.
- VPC with private subnets for data tiers; security groups as firewalls.
- Encrypt at rest (KMS) and in transit (TLS).
- Control cost: right-size, use Savings Plans/Spot for non-critical, set budgets/alarms,
  lifecycle-tier S3 data.

## Reference Topology

```
Route 53 → CloudFront → ALB → EKS/Fargate services
                                   ├── ElastiCache (Redis)
                                   ├── RDS/Aurora (Multi-AZ)
                                   ├── DynamoDB
                                   ├── MSK (Kafka) → worker services
                                   └── S3
        Observability: CloudWatch + X-Ray   Secrets: Secrets Manager
```

## Output of This Stage

A service mapping (each component → AWS service), multi-AZ HA plan, IAM/network
boundaries, and an IaC approach.
