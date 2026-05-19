# 11. Scalable production-ready architecture

## Target production topology

```mermaid
flowchart TB
    subgraph Internet
        USERS[Users]
        CDN[CDN - static assets]
    end

    subgraph DMZ
        WAF[WAF / DDoS protection]
        INGRESS[Ingress Controller]
    end

    subgraph Cluster
        GW_PODS[API Gateway x N]
        SVC_PODS[Microservices x replicas each]
        EUREKA[Eureka cluster]
        CONFIG[Config Server HA]
    end

    subgraph DataTier
        PG_PRIMARY[(PostgreSQL Primary)]
        PG_REPLICA[(Read Replicas)]
        REDIS_CLUSTER[(Redis Cluster)]
        MQ[(Message Broker)]
    end

    USERS --> CDN
    USERS --> WAF --> INGRESS --> GW_PODS
    CDN --> USERS
    GW_PODS --> SVC_PODS
    SVC_PODS --> EUREKA
    SVC_PODS --> CONFIG
    SVC_PODS --> PG_PRIMARY
    SVC_PODS --> PG_REPLICA
    SVC_PODS --> REDIS_CLUSTER
    SVC_PODS --> MQ
```

## Horizontal scaling strategy

| Component | Scale trigger | Strategy |
|-----------|---------------|----------|
| API Gateway | CPU > 70%, p95 latency | HPA on CPU; stateless pods |
| product-service | RPS, cache miss rate | Replicas + Redis + read replica |
| cart-service | Session count | Redis cluster; sticky sessions not required |
| order-service | Checkout queue depth | Replicas; partition by userId in saga |
| auth-service | Login RPS | Replicas; Redis for session/blacklist |
| payment-service | Webhook backlog | Low replicas; idempotent consumers |

## Stateless services

All JVM services designed **stateless** — session in JWT + Redis only. Enables rolling deploys and arbitrary pod count.

## Caching layers

1. **CDN**: static JS/CSS/images from frontend build
2. **Redis**: product detail, category tree, cart
3. **HTTP Cache-Control**: public product GET at gateway (short TTL)
4. **JPA second-level cache**: disabled initially; enable selectively if profiling warrants

## Database scaling

- **Per-service DB** — blast radius contained
- **Connection limits**: `pool-size = (cores * 2) + spindle` per instance
- **Read replicas** for product-service and review-service
- **Partitioning** (future): `orders` by `created_at` monthly for archival

## Deployment strategy

| Stage | Method |
|-------|--------|
| CI | Maven test + Docker build + Trivy scan |
| CD | Blue/green or rolling update on K8s |
| Config | Config Server git tag per environment |
| Secrets | Vault / AWS Secrets Manager — never in git |

## High availability

| Service | HA approach |
|---------|-------------|
| Eureka | 2+ peers in peer-aware mode |
| Config Server | 2 instances + git backend |
| PostgreSQL | Managed RDS/Cloud SQL with Multi-AZ |
| Redis | Sentinel or Elasticache cluster |
| Gateway | Min 2 replicas behind LB |

## Observability (production)

- **Metrics**: Micrometer → Prometheus → Grafana dashboards per service
- **Logs**: JSON to ELK/OpenSearch; correlation ID across trace
- **Traces**: OpenTelemetry → Jaeger (checkout path instrumented first)
- **Alerts**: error rate, payment failure rate, inventory reservation failures

## Security in production

- Private cluster network; only gateway public
- mTLS between services (service mesh optional — Istio Phase 6)
- Network policies: order-service may call inventory; browser cannot
- Secrets rotation for DB and JWT signing keys
- WAF rules for OWASP Top 10

## Disaster recovery

- RPO: 1 hour (DB PITR)
- RTO: 4 hours for full region failover (stretch goal)
- Runbooks in `docs/deployment/`

## Capacity planning (initial targets)

| Metric | Target |
|--------|--------|
| Concurrent users | 10,000 |
| Catalog RPS | 5,000 (cached) |
| Checkout RPS | 200 |
| p95 API latency (read) | < 200ms |
| p95 checkout | < 2s |

## Cost optimization

- Autoscale non-prod to zero nights/weekends
- Right-size JVM containers (512Mi–1Gi start)
- Shared dev PostgreSQL; isolated prod databases
