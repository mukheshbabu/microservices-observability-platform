# Microservices Monitoring Platform

A hands-on, end-to-end example of a **connected microservices system** (a mini e-commerce shop) with
a **React frontend**, production-grade **observability** (metrics, logs, and distributed tracing) and
**resilience** (retry, circuit breaker, timeouts). Everything runs locally with a single command via
Docker Compose, and also ships as Kubernetes manifests.

> Built with Spring Boot, React, Docker, Kubernetes, Prometheus, Grafana, the ELK stack,
> Micrometer Tracing, and Resilience4j.

---

## Architecture

A **React frontend** (served by nginx) is the public entry point; nginx also reverse-proxies `/api`
to the **API gateway**, so the browser talks to a single origin (no CORS). The gateway routes to the
Spring Boot services; `order-service` calls the other four to fulfil an order (verify user, price
product, charge payment, then notify). Every service exposes metrics, ships logs, and propagates a
trace id.

```
                                  browser
                                    │
                                    ▼
                          ┌────────────────────┐
                          │  frontend (nginx)  │  :18000  (SPA + proxies /api)
                          └─────────┬──────────┘
                                    │ /api/...
                                    ▼
                          ┌────────────────────┐
                          │    api-gateway     │  :18080  (/api/... -> routes)
                          └─────────┬──────────┘
             ┌──────────────────────┼────────────────────────┐
             ▼                      ▼                        ▼
      ┌─────────────┐       ┌───────────────┐        ┌───────────────┐
      │user-service │       │product-service│        │ order-service │
      │   :18081    │       │    :18082     │        │    :18083     │
      └─────────────┘       └───────────────┘        └───────┬───────┘
                        calls user + product + payment +     │
                        notification                          │
             ┌───────────────────┬───────────────────┬───────┴───────────┐
             ▼                   ▼                   ▼                   ▼
      user-service        product-service      payment-service    notification-service
                                                   :18085                :18084

   Observability (all services):
     metrics  → Prometheus (:19090) → Grafana (:13200)
     logs     → Logstash (:15001) → Elasticsearch (:19200) → Kibana (:15601)
     tracing  → shared traceId in every log line (Micrometer/Brave)
```

- **Metrics path:** each service exposes `/actuator/prometheus` → **Prometheus** scrapes → **Grafana** visualizes.
- **Logs path:** each service ships JSON logs (tagged with `service`) → **Logstash** → **Elasticsearch** → **Kibana**.
- **Tracing:** a request that spans services carries one `traceId`, searchable across all logs.

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Frontend | React 18 + Vite, served by nginx (also proxies `/api`) |
| Language / Framework | Java 17, Spring Boot 3.3 |
| API gateway | Spring Cloud Gateway |
| Build | Maven |
| Containerization | Docker (multi-stage build) |
| Orchestration | Docker Compose + Kubernetes (Docker Desktop) |
| Metrics | Spring Boot Actuator, Micrometer, Prometheus, Grafana |
| Logs | Logstash, Elasticsearch, Kibana (ELK) |
| Tracing | Micrometer Tracing (Brave) |
| Resilience | Resilience4j (retry + circuit breaker), request timeouts |

---

## Prerequisites

- Docker Desktop (with Docker Compose v2+)
- (Optional, for the Kubernetes part) Kubernetes enabled in Docker Desktop
- (Optional, for local dev without Docker) Java 17 + Maven

---

## Quick start (the whole platform, one command)

```bash
docker compose up -d --build
```

> Host ports use a **+10000 scheme** (e.g. gateway `8080` → `18080`) to avoid clashing with other
> local work and Windows-reserved port ranges. Ports **inside** the containers are unchanged.

Then open:

| Service | URL | Notes |
|---------|-----|-------|
| **Frontend (shop UI)** | http://localhost:18000 | **start here** — browse, pick a user, place orders |
| API gateway | http://localhost:18080/api/users | single entry point → routes to services |
| user-service | http://localhost:18081/users | users |
| product-service | http://localhost:18082/products | product catalog |
| order-service | http://localhost:18083/orders | creates orders (calls the others) |
| notification-service | http://localhost:18084 | POST `/notify` |
| payment-service | http://localhost:18085 | POST `/payments` (declines total > $1000) |
| hello-service | http://localhost:18090/hello | Phase 1 demo service |
| Prometheus | http://localhost:19090 | Status → Targets to see scrape health |
| Grafana | http://localhost:13200 | default `admin` / `admin` (override via `.env`, see `.env.example`) |
| Elasticsearch | http://localhost:19200 | raw log store API |
| Kibana | http://localhost:15601 | data view `microservices-logs-*`, then Discover |

Stop everything:

```bash
docker compose down
```

---

## Using the system (through the gateway)

```bash
# list users / products
curl http://localhost:18080/api/users
curl http://localhost:18080/api/products

# place an order: order-service verifies the user, prices the product, charges
# payment, stores the order, then sends a (best-effort) notification.
curl -X POST http://localhost:18080/api/orders \
     -H "Content-Type: application/json" \
     -d '{"userId":1,"productId":2,"quantity":3}'

# a total over $1000 is declined by payment-service -> HTTP 402
curl -X POST http://localhost:18080/api/orders \
     -H "Content-Type: application/json" \
     -d '{"userId":1,"productId":1,"quantity":2}'   # 2 laptops = $1999.98
```

Order outcomes: `201` created (with a `transactionId`), `400` user/product not found,
`402` payment declined, `502` a required dependency is down/circuit-open.

Gateway routes: `/api/users/**` → user-service, `/api/products/**` → product-service,
`/api/orders/**` → order-service.

---

## Frontend (shop UI)

A small **React + Vite** single-page app in [`frontend/`](./frontend) provides a storefront:
browse the product catalog, pick which user you are, set a quantity, and place an order. Successful
orders show a confirmation (with the total and the notification recipient) and appear in the orders
list; a missing user/product shows the backend's `400` message, and a downed dependency shows the
`502` message — so you can see the resilience behavior from the UI.

It is served by an **nginx** container that also reverse-proxies `/api` to the api-gateway, so the
browser only ever talks to one origin (no CORS setup needed).

- With the stack running (`docker compose up -d --build`), just open **http://localhost:18000**.
- Frontend-only dev loop (hot reload) while the backend runs in Docker:

```bash
cd frontend
npm install
npm run dev          # http://localhost:5173, proxies /api -> http://localhost:18080
```

---

## Observability

### Metrics — Grafana
An auto-provisioned dashboard **"Microservices Overview"** (login `admin`/`admin`) shows, per service:
services up/down, request rate, error rate (4xx/5xx), p95 latency, JVM heap, and the
**circuit-breaker state** for order-service.

### Logs — Kibana
All services log JSON to Logstash with a `service` field, stored in `microservices-logs-*`.
Create that data view in Kibana → **Discover**, then filter e.g. `service: "order-service"`.

### Tracing — one request across services
A single order produces one shared `traceId` in the logs of every service it touches, e.g.:

```
traceId=6a8c... order-service          Creating order...
traceId=6a8c... user-service           Returning user Alice
traceId=6a8c... product-service        Returning product Laptop
traceId=6a8c... notification-service   NOTIFY -> ...
```

Filter `traceId: "<id>"` in Kibana to see one request end-to-end.

---

## Resilience (order-service)

Each downstream call (`user`, `product`, `payment`, `notification`) is wrapped with **Resilience4j**
and a **2s timeout**:
- **Retry** transient failures a few times.
- **Circuit breaker** trips open after repeated failures and fails fast (no hammering a dead service),
  then half-opens to test recovery.
- A missing user/product (HTTP 404) is treated as a valid business result (→ 400), not a failure.
- A **declined payment** is a normal business result (→ 402), not a failure — so it doesn't trip the breaker.
- A required downstream that is down/timing out → HTTP **502**.

Try it: `docker compose stop payment-service`, then place an order — you'll get fast 502s and the
circuit-breaker panel in Grafana will light up. `docker compose start payment-service` to recover.

---

## Running on Kubernetes (alternative to Compose)

Manifests for all six services live in [`k8s/`](./k8s) (Deployment + Service + health probes).

```bash
# 1) build images via Compose, then tag them for the cluster
docker compose build
for s in user-service product-service notification-service payment-service order-service api-gateway; do
  docker tag microservices-monitoring-$s:latest $s:1.0
done

# 2) don't run Compose and K8s at once
docker compose down

# 3) deploy
kubectl apply -f k8s/
kubectl get pods                       # wait for all READY 1/1

# 4) use it (api-gateway is a NodePort)
curl http://localhost:30080/api/users

# self-healing & scaling
kubectl delete pod -l app=user-service         # K8s recreates it
kubectl scale deployment order-service --replicas=4

# tear down
kubectl delete -f k8s/
```

---

## Project structure

```
microservices-monitoring/
├── docker-compose.yml              # runs the entire stack (13 containers)
├── README.md
├── .gitignore
├── frontend/                       # React + Vite shop UI (nginx serves + proxies /api)
├── api-gateway/                    # Spring Cloud Gateway (single entry point)
├── user-service/                   # users        (leaf)
├── product-service/                # products     (leaf)
├── notification-service/           # notifications (leaf)
├── payment-service/                # payments      (leaf; declines total > $1000)
├── order-service/                  # orders — calls the 4 services above (Resilience4j)
├── hello-service/                  # Phase 1 demo service (+ its own k8s/)
├── k8s/                            # Kubernetes manifests for the 6 services
└── monitoring/
    ├── prometheus.yml              # scrape config (all services)
    ├── grafana/provisioning/...    # datasource + auto-loaded dashboard
    └── logstash/pipeline/logstash.conf
```

---

## Notes

- For learning simplicity, Elasticsearch security (auth/TLS) is **disabled** — do **not** use this
  configuration in production.
- Elasticsearch heap is capped at 512 MB (`ES_JAVA_OPTS`) to run comfortably on a laptop.
- Services keep data **in memory** (no database yet), so a scaled service's replicas don't share
  state. A shared database would be needed for production use.
