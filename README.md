# springboot-production-template

Production-ready **Spring Boot 3** template with **OpenAPI/Swagger UI**, **structured JSON logs**, and a complete **observability stack** using **Micrometer + Prometheus + Grafana**,and centralized log analytics via the **ELK stack (Elasticsearch + Logstash + Kibana)** — fully runnable via **Docker Compose**.

---

**Author: Saurav Sarangi**

---

## What this template gives you

### API + Docs
- Spring Boot REST API scaffold
- **OpenAPI** spec generated at runtime
- **Swagger UI** for interactive API testing

### Observability (the main highlight)
- **Micrometer** instruments:
    - HTTP request count + latency (including histograms for p95/p99)
    - JVM metrics (heap, GC, threads)
    - process/system metrics
- **Prometheus**:
    - scrapes metrics from the app’s `/actuator/prometheus`
    - stores historical time-series in a persistent **TSDB volume**
- **Grafana**:
    - pre-provisioned Prometheus datasource + dashboards
    - visualize latency, throughput, JVM metrics, etc.

### Docker-first
- `docker compose up -d --build` brings up:
    - Spring Boot app
    - Prometheus
    - Grafana
- Ports are mapped for easy local access

---

## Architecture (high-level)

**Micrometer + Actuator** exposes metrics from the app  
➡ Prometheus **pulls/scrapes** those metrics over HTTP  
➡ Prometheus stores them in its **TSDB**  
➡ Grafana queries Prometheus and renders dashboards

This setup follows the standard production pattern:
- App **exposes**
- Prometheus **scrapes + stores**
- Grafana **visualizes**

---

## Prerequisites
- Java 21 (for building locally) OR just Docker (to run)
- Maven 3+
- Docker Desktop (with Docker Compose v2)

---

## Quick start (recommended)

### 1) Build the Spring Boot jar
```bash
mvn clean package -DskipTests
```

### 2) Start the full stack
```bash
docker compose up -d --build
```

### 3) Verify containers
```bash
docker ps
```

---

## Endpoints (local)

> Note: the app runs on container port **8089**, mapped to host **8080**.

### Spring Boot app
- API base: `http://localhost:8080/api/v1`
- Example endpoint: `http://localhost:8080/api/v1/hello?name=Saurav`

### OpenAPI + Swagger UI
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### Spring Boot Actuator
- Health: `http://localhost:8080/actuator/health`
- Prometheus metrics: `http://localhost:8080/actuator/prometheus`

### Prometheus
- UI: `http://localhost:9090`

### Grafana
- UI: `http://localhost:3000`
- Default login: `admin / admin` (Grafana may prompt you to change password)

---

## Observability details

### What metrics are captured
Micrometer captures:
- **HTTP metrics**
    - request rate, status codes, latency
    - histogram buckets (enables p95/p99)
- **JVM metrics**
    - heap/non-heap usage
    - GC stats
    - thread counts
- **System/process metrics**
    - CPU usage, uptime, etc.

### Histogram (p95/p99) support
This template enables HTTP request latency histograms so Prometheus exports:
- `http_server_requests_seconds_bucket`
- `http_server_requests_seconds_count`
- `http_server_requests_seconds_sum`

This enables tail latency charts like p95/p99 in Grafana.

#### Example PromQL: p95 by endpoint
```promql
histogram_quantile(
  0.95,
  sum(rate(http_server_requests_seconds_bucket{uri!~"/actuator.*", uri!="UNKNOWN"}[5m])) by (le, uri)
)
```

---

## Prometheus TSDB persistence (important)
Prometheus stores time-series in its internal **TSDB**.  
This repo uses a **named Docker volume** so metrics history survives container recreation.

- Prometheus TSDB path: `/prometheus`
- Retention (example): `7d`

> If you run `docker compose down -v`, volumes are deleted and metrics history resets.

---

## Generate traffic for dashboards
After starting everything, generate some traffic:

PowerShell:
```powershell
1..50 | % { iwr "http://localhost:8080/api/v1/hello?name=req-$_" -UseBasicParsing | Out-Null }
```

Then open Grafana and refresh the dashboard panels.

---

## Docker Compose overview

Services:
- **app**: Spring Boot REST API (port mapping: `8080 -> 8089`)
- **prometheus**: scrapes `/actuator/prometheus` and stores metrics (persistent volume)
- **grafana**: visualizes metrics from Prometheus (provisioning folder included)

---

## Troubleshooting

### App container exits immediately
Check logs:
```bash
docker logs sb-template-app --tail 200
```

Common causes:
- Java version mismatch (jar built with Java 21 but container uses Java 17)
- wrong jar copied into image (ensure `mvn package` succeeded)

### Prometheus target shows DOWN
Prometheus scrapes using Docker DNS, so target must use:
- `app:8089` (container port), not `localhost` and not host port 8080

Check in Prometheus UI:
- `Status -> Targets`

### Grafana shows no data
- Ensure Prometheus target is UP
- Generate traffic to create metrics samples
- Confirm app exposes `/actuator/prometheus`

---

## Project structure (typical)
```text
springboot-production-template/
  src/main/java/...           # API + config
  src/main/resources/
    application.yml
  prometheus/
    prometheus.yml            # scrape config
  grafana/
    provisioning/             # datasource + dashboards
  Dockerfile
  docker-compose.yml
```

---
