# Food Delivery Platform

A microservices-based food delivery platform built with Spring Boot and Spring Cloud, developed incrementally following a 50-day, 8-week build guide. It covers the full backend journey: service discovery and configuration, an API gateway, JWT authentication, a restaurant catalog, an event-driven order saga over Kafka, delivery and notifications, real-time tracking, caching and search, full observability, and AI-powered recommendations.

> **Status:** Under active development, built day-by-day against the guide below. Not all services/phases are implemented yet.

---

## Architecture

The system is a set of independently deployable Spring Boot services coordinated through a config server, a discovery server, and an API gateway, communicating **synchronously** via OpenFeign (with Resilience4j) and **asynchronously** via Kafka events.

```
                       ┌──────────────┐
        clients ─────▶ │ API Gateway  │ (edge security, routing, rate limiting)
                       └──────┬───────┘
                              │
        ┌────────────┬────────┼─────────┬──────────────┬───────────────────┐
        ▼            ▼        ▼         ▼              ▼                   ▼
     auth       restaurant  order    payment       delivery         notification / recommendation
        │            │        │         │              │
        └── each owns its own PostgreSQL database ──────┘
                              │
                    Kafka event bus (order/payment/delivery/user/catalog events)

  Cross-cutting: Config Server · Eureka Discovery · Redis · Elasticsearch
  Observability: Prometheus · Grafana · Zipkin · Micrometer Tracing
```

**Key principles**

- **One database per service** — services never share a database or read each other's tables.
- **Schema by migration** — every schema change is a Flyway migration; Hibernate runs in `validate` mode, never `create`.
- **Events are keyed by aggregate id** — usually the `orderId`.
- **Config is externalized** — no secrets or environment values are hard-coded; they live in the config service or environment variables.

---

## Services

### Business services

| Service | Responsibility |
|---|---|
| `auth-service` | User accounts, registration, login, JWT issuance, refresh/logout |
| `restaurant-service` | Restaurant catalog and menus, browse/search, caching |
| `order-service` | Order placement, order state machine / saga orchestration, Feign calls to restaurant, resilience |
| `payment-service` | Payment processing and refunds (Kafka consumer) |
| `delivery-service` | Agent assignment, delivery status, real-time agent location (WebSocket) |
| `notification-service` | Customer/agent notifications |
| `recommendation-service` | AI embeddings and recommendation endpoints |

### Infrastructure services

| Service | Responsibility |
|---|---|
| `infra-config-service` | Spring Cloud Config Server (serves `config-repo`, port 8888) |
| `infra-discovery-service` | Eureka service registry (port 8761) |
| `infra-api-gateway` | Spring Cloud Gateway — public entry point, edge security, filters (port 8080) |

---

## Tech Stack

- **Language / runtime:** Java 21
- **Frameworks:** Spring Boot, Spring Cloud (Config, Eureka, Gateway, OpenFeign)
- **Resilience:** Resilience4j (circuit breakers, retries)
- **Messaging:** Apache Kafka (KRaft mode, no ZooKeeper)
- **Datastores:** PostgreSQL (one DB per service), Redis (cache, locks, rate limiting), Elasticsearch (search)
- **Persistence:** Spring Data JPA + Flyway migrations
- **Mapping / boilerplate:** MapStruct, Lombok
- **Real-time:** WebSocket / STOMP (order & delivery tracking)
- **Security:** JWT-based auth; gateway edge security + resource-server validation
- **Observability:** Micrometer + Prometheus + Grafana (metrics), Micrometer Tracing + Zipkin (tracing), ELK/Loki (structured logging)
- **AI:** Embeddings-based recommendations
- **Build & delivery:** Maven (multi-module monorepo), Docker / Docker Compose, GitHub Actions CI/CD

---

## Repository Layout

```
food-delivery-platform/
├── pom.xml                       # parent POM: shared versions, <modules> list
├── docker-compose.infra.yml      # postgres, kafka, redis, es, prometheus, grafana, zipkin
├── docker-compose.apps.yml       # all built service images
├── .github/workflows/ci.yml      # CI pipeline
├── config-repo/                  # git-backed config read by config-service
│   ├── application.yml           # shared defaults for every service
│   ├── auth-service.yml
│   └── order-service.yml ...
├── infra-config-service/
├── infra-discovery-service/
├── infra-api-gateway/
├── auth-service/  restaurant-service/  order-service/  payment-service/
├── delivery-service/  notification-service/  recommendation-service/
└── shared-events/                # (optional) shared event DTO definitions
```

**Standard internal layout of a business service**

```
<service>/
├── pom.xml
├── Dockerfile
└── src/main/
    ├── resources/
    │   ├── application.yml        # minimal; most config comes from config-service
    │   └── db/migration/          # Flyway scripts V1__init.sql, V2__...
    └── java/com/fdp/<service>/
        ├── config/                # security, kafka, redis, openapi, resilience beans
        ├── controller/            # thin REST controllers (HTTP only)
        ├── service/impl/          # business logic, orchestration, transactions
        ├── repository/            # Spring Data JPA repositories
        ├── entity/                # @Entity JPA classes
        ├── dto/request/  dto/response/
        ├── mapper/                # entity <-> DTO mapping (MapStruct)
        ├── client/                # OpenFeign clients to other services
        ├── messaging/producer/  messaging/consumer/
        ├── event/                 # event payload definitions
        ├── exception/             # custom exceptions + @RestControllerAdvice
        └── websocket/             # STOMP config & handlers
```

---

## Conventions

- **Base package per service:** `com.fdp.<service>` (e.g. `com.fdp.order`).
- **Databases:** `authdb`, `restaurantdb`, `orderdb`, `paymentdb`, `deliverydb`, `notificationdb`.
- **Kafka topics:** `order-events`, `payment-events`, `delivery-events`, `user-events`, `catalog-events`; the message key is the aggregate id (usually `orderId`).

---

## Getting Started

### Prerequisites

| Tool | Version | Notes |
|---|---|---|
| JDK | Java 21 (Temurin/OpenJDK) | Runtime & compiler for every service |
| Maven | 3.9+ | Build tool; the `mvnw` wrapper is committed per module |
| Docker Desktop | latest | Runs infra containers and service images |
| Docker Compose | v2 (bundled) | One-command local stack |
| IntelliJ IDEA | latest | With the Lombok plugin + annotation processing enabled |
| Git | latest | Config service reads config from a Git repo |
| HTTP client | Postman / HTTPie / curl | Manual endpoint testing |

### 1. Bring up infrastructure first

Always start a session by bringing up infra, so Postgres, Kafka, and Redis are ready before any service starts:

```bash
docker compose -f docker-compose.infra.yml up -d
```

Verify:

```bash
docker compose ps            # all containers healthy
redis-cli ping               # expect PONG
psql -U postgres -c "\l"     # lists the per-service databases
```

### 2. Build everything

```bash
mvn clean install
```

### 3. Run services

Start the infrastructure services first (config → discovery → gateway), then the business services. Each service registers with Eureka on startup.

### Port map

| Component | Port | Component | Port |
|---|---|---|---|
| API Gateway (public) | 8080 | Postgres | 5432 |
| Config Server | 8888 | Kafka | 9092 |
| Eureka | 8761 | Redis | 6379 |
| Business services | random / 81xx | Elasticsearch | 9200 |
| Prometheus | 9090 | Grafana | 3000 |
| Zipkin | 9411 | kafka-ui | 8085 |

---

## Build Roadmap (8 weeks / 50 days)

| Week | Theme | Days | Phase |
|---|---|---|---|
| 1 | Foundations & Infrastructure | 1–6 | 0–1 |
| 2 | Gateway & Auth Foundations | 7–12 | 1–2 |
| 3 | Secure the Edge & Restaurant Catalog | 13–18 | 2–3 |
| 4 | Order Service & the Synchronous Slice | 19–24 | 3 |
| 5 | Kafka Events & the Order Saga | 25–30 | 4 |
| 6 | Delivery, Notifications & Refunds | 31–36 | 5 |
| 7 | Real-Time, Caching & Search | 37–42 | 6 |
| 8 | Observability, AI & Hardening | 43–50 | 7–9 |

<details>
<summary>Day-by-day breakdown</summary>

**Week 1 — Foundations & Infrastructure**
1. Environment Setup · 2. Project Skeleton · 3. Core Infra Compose · 4. Observability Infra · 5. Config Service · 6. Discovery + Buffer

**Week 2 — Gateway & Auth Foundations**
7. API Gateway · 8. Gateway Filters · 9. Auth Data Layer · 10. Registration · 11. Login + JWT · 12. Refresh / Me / Logout + Buffer

**Week 3 — Secure the Edge & Restaurant Catalog**
13. Edge + Resource-Server Security · 14. Auth Tests & Docs · 15. Restaurant Data Layer · 16. Restaurant Logic · 17. Restaurant API · 18. Browse + Cache + Buffer

**Week 4 — Order Service & the Synchronous Slice**
19. Order Data Layer · 20. Place-Order Logic · 21. Feign to Restaurant · 22. Resilience4j · 23. Order API · 24. Integration Test + Milestone

**Week 5 — Kafka Events & the Order Saga**
25. Kafka Wiring · 26. Publish OrderCreated · 27. State Machine · 28. Reliability: Retry, DLT, Idempotency · 29. Payment Consumer · 30. Close the Loop + Buffer

**Week 6 — Delivery, Notifications & Refunds**
31. Delivery Data Layer · 32. Assign Agent · 33. Delivery Status · 34. Order Reacts to Delivery · 35. Notifications · 36. Refunds + Buffer

**Week 7 — Real-Time, Caching & Search**
37. (Real-Time kickoff) · 38. WebSocket Agent Location · 39. Cache + Invalidation · 40. Elasticsearch Indexing · 41. Search API · 42. Reindex / CQRS + Buffer

**Week 8 — Observability, AI & Hardening**
43. Metrics · 44. Distributed Tracing · 45. Centralized Logging · 46. AI Embeddings · 47. AI Endpoints · 48. Dockerize the Fleet · 49. CI/CD · 50. Finalize + Done

</details>

---

## Definition of Done (every increment)

- Compiles and boots; the service registers with Eureka.
- Any schema change is a Flyway migration; Hibernate stays on `validate`, never `create`.
- At least a happy-path and a failure-path unit test for the logic added.
- Endpoints return the correct status codes (checked with Postman/HTTPie).
- No secrets or environment values hard-coded — they live in the config service or environment variables.
- Committed with a clear message.

---

## Observability

The three pillars are wired in from early on:

| Pillar | Tooling | Answers |
|---|---|---|
| Metrics | Actuator + Micrometer → Prometheus → Grafana | Orders/sec? p99 latency? error rate? JVM health? |
| Tracing | Micrometer Tracing → Zipkin | A slow request — which service and call caused it? |
| Logging | Structured logs → ELK / Loki | What happened around 14:03 for order 5821? |
