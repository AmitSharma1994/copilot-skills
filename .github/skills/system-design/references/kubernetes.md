# Kubernetes

Kubernetes (K8s) orchestrates containers: scheduling, scaling, self-healing, and
networking. Use it when you need portable, declarative orchestration of many services.

## Core Objects

| Object         | Purpose                                                    |
|----------------|------------------------------------------------------------|
| **Pod**        | Smallest unit; one or more containers sharing network/storage |
| **Deployment** | Manages a replicated, self-healing set of Pods + rollouts  |
| **ReplicaSet** | Keeps N Pod replicas running (managed by Deployment)       |
| **Service**    | Stable network endpoint + load balancing for Pods          |
| **Ingress**    | HTTP(S) routing into the cluster (host/path rules, TLS)    |
| **ConfigMap**  | Non-secret configuration                                   |
| **Secret**     | Sensitive config (base64; encrypt at rest)                 |
| **Namespace**  | Logical isolation / multi-tenancy                          |
| **StatefulSet**| Stable identity + storage for stateful apps (DBs, Kafka)   |
| **DaemonSet**  | One Pod per node (agents, log shippers)                    |
| **Job/CronJob**| Run-to-completion / scheduled tasks                        |

## Scaling

- **HPA (Horizontal Pod Autoscaler)** — add/remove Pods on CPU/memory/custom metrics.
- **VPA** — right-size Pod resource requests.
- **Cluster Autoscaler** — add/remove nodes when Pods can't be scheduled.
- Set **resource requests/limits** so the scheduler and HPA work correctly.

## Self-Healing & Health

- **Liveness probe** — restart a hung container.
- **Readiness probe** — keep traffic away until the Pod is ready.
- **Startup probe** — protect slow-starting apps from premature liveness kills.
- Kubernetes reschedules Pods off failed nodes automatically.

## Rollouts

- **RollingUpdate** (default) — gradual, zero-downtime; tune `maxSurge`/`maxUnavailable`.
- **Rollback** — `kubectl rollout undo deployment/<name>`.
- Advanced: blue-green / canary via service mesh or progressive delivery tools.

## Config & Secrets

- Externalize config in **ConfigMaps**; secrets in **Secrets** (+ encryption / external manager).
- Inject as env vars or mounted files; never bake into images.

## Networking

- **Service** types: `ClusterIP` (internal), `NodePort`, `LoadBalancer` (cloud LB).
- **Ingress** + controller (NGINX, ALB) for HTTP routing and TLS termination.
- **NetworkPolicies** to restrict Pod-to-Pod traffic (zero-trust).

## Reliability Tips

- Spread replicas across nodes/zones with **anti-affinity** / topology spread.
- Use **PodDisruptionBudgets** to keep minimum availability during maintenance.
- Centralize logs/metrics (Prometheus + Grafana, or CloudWatch on EKS).

## On AWS

- **Amazon EKS** (managed control plane) + managed node groups or Fargate.
- Pair with ALB Ingress Controller, IAM Roles for Service Accounts (IRSA),
  and Cluster Autoscaler / Karpenter.

## Minimal Deployment Example

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: api
spec:
  replicas: 3
  selector:
    matchLabels: { app: api }
  template:
    metadata:
      labels: { app: api }
    spec:
      containers:
        - name: api
          image: myrepo/api:1.0.0
          ports: [{ containerPort: 8080 }]
          resources:
            requests: { cpu: "250m", memory: "256Mi" }
            limits:   { cpu: "500m", memory: "512Mi" }
          readinessProbe:
            httpGet: { path: /healthz, port: 8080 }
            initialDelaySeconds: 5
          livenessProbe:
            httpGet: { path: /healthz, port: 8080 }
            initialDelaySeconds: 10
```

## Output of This Stage

Workloads mapped to Deployments/StatefulSets, Services + Ingress defined, HPA and
resource requests set, and probes + rollout strategy configured.
