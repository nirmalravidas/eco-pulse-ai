# EcoPulse AI — Climate & Sustainability Analytics Platform

## Project Summary

EcoPulse AI is a backend-first sustainability analytics platform built as a microservices project. It showcases:

- A **Spring Boot backend** for authentication, dataset ingestion, analytics, and monitoring.
- A **Python FastAPI AI service** for dataset analysis, prediction stubs, and summary generation.
- A **full local stack** with PostgreSQL, Redis, Prometheus, Grafana, and Alertmanager.
- Docker Compose orchestration for end-to-end development and testing.

This repository is resume-ready for backend engineering, AI integration, data analytics, and observability.

---

## Key Features

- JWT authentication with login, refresh token, and logout.
- User management and role-capable auth architecture.
- CSV and Excel dataset upload, parsing, and metadata storage.
- Analytics endpoints integrated with the AI microservice.
- Redis-backed rate limiting for production readiness.
- Prometheus metrics, Grafana dashboard, and Alertmanager alerting.
- Docker Compose full-stack development environment.

---

## Architecture Overview

The project includes the following services:

- `backend/`: Spring Boot REST API
- `ai-service/`: FastAPI AI analytics microservice
- `postgres`: PostgreSQL database
- `redis`: Redis cache and rate limiter store
- `prometheus`: Metrics scraping and alerting
- `grafana`: Dashboard visualization
- `alertmanager`: Alert routing and notification rules

---

## Tech Stack

- Java 11, Spring Boot, Spring Security, Spring Data JPA
- PostgreSQL, Redis
- Python 3, FastAPI, pandas, scikit-learn stub
- Docker Compose
- Prometheus, Grafana, Alertmanager
- JUnit, H2 for backend tests

---

## Prerequisites

- Docker Engine with Compose V2
- Java 11 for local backend development
- Python 3.10+ for local AI service development
- Maven (optional if running backend locally)

---

## Run the Full Stack

### Recommended: Docker Compose

```bash
cd /home/nirmalravidas/code-play/projects/spring/EcoPulse-AI
make up
```

If `make` is unavailable:

```bash
docker compose up --build
```

### Stop the stack

```bash
make down
```

or

```bash
docker compose down
```

---

## Local Development

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

### AI Service

```bash
cd ai-service
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn main:app --reload
```

---

## Backend Environment Variables

Set these variables before running locally or override them in Docker Compose:

```bash
export JDBC_DATABASE_URL=jdbc:postgresql://localhost:5432/ecopulse
export DB_USER=postgres
export DB_PASS=password
export JWT_SECRET=your_secret_here
export REDIS_HOST=redis
export REDIS_PORT=6379
```

---

## API Reference

### Authentication

- `POST /auth/register`
  - Request: `{ "name", "email", "password", "role" }`
  - Registers a user.

- `POST /auth/login`
  - Request: `{ "email", "password" }`
  - Returns `{ token, refreshToken }`.

- `POST /auth/refresh`
  - Request: `{ "refreshToken" }`
  - Returns a new JWT.

- `POST /auth/logout`
  - Request: `{ "refreshToken" }`
  - Revokes the refresh token.

### Datasets

- `POST /api/datasets/upload`
  - Uploads CSV/Excel dataset files.
  - Optional `title` and `type` fields.
  - Returns dataset metadata and parsed summary.

- `GET /api/datasets`
  - Lists all uploaded datasets.

- `GET /api/datasets/{id}`
  - Retrieves dataset metadata by ID.

- `DELETE /api/datasets/{id}`
  - Deletes a dataset record.

### Analytics

- `POST /api/analytics/generate`
  - Request: `{ "text": "..." }`
  - Returns AI-generated summary via `ai-service`.

- `POST /api/analytics/predict`
  - Request: `{ "text": "..." }`
  - Returns prediction stub output.

---

## AI Service Endpoints

- `GET /`
  - Health check endpoint.

- `POST /ai/analyze`
  - Accepts CSV uploads or base64 file payloads.
  - Returns dataset summary.

- `POST /ai/predict`
  - Returns mocked prediction responses.

- `POST /ai/generate-summary`
  - Returns a naive summary for provided text.

---

## Monitoring and Observability

- Backend health: `GET /health`
- Prometheus metrics: `GET /actuator/prometheus`
- Grafana dashboard: `http://localhost:3000`
- Alertmanager UI: `http://localhost:9093`

### Included monitoring

- Prometheus scraping of backend metrics
- Grafana dashboard for request rate and latency
- Alertmanager rules for backend downtime, high error rate, and latency

---

## Testing

### Backend tests

```bash
cd backend
./mvnw test
```

Tests use an in-memory H2 database and verify parser behavior and auth flows.

---

## Project Structure

```text
EcoPulse-AI/
├── ai-service/                  # Python FastAPI AI microservice
├── backend/                     # Spring Boot backend service
├── grafana/                     # Grafana provisioning and dashboards
├── alertmanager/                # Alertmanager configuration
├── prometheus.yml               # Prometheus scrape config
├── prometheus.rules.yml         # Alerting rule definitions
├── docker-compose.yml           # Full local development stack
├── Makefile                     # Convenience commands
└── README.md                    # Project documentation
```

---

## Resume Messaging

Use these bullets for your resume or LinkedIn profile:

- Built an AI-powered climate analytics platform using Spring Boot, FastAPI, PostgreSQL, Redis, Prometheus, Grafana, and Docker Compose.
- Implemented JWT authentication with refresh tokens, dataset ingestion, CSV/Excel parsing, AI integration, and monitoring.
- Added observability and alerting via Prometheus, Grafana dashboards, and Alertmanager.

---

## Future Improvements

Potential enhancements:

- Add a React/Next.js frontend dashboard.
- Integrate real machine learning models for AQI and emissions forecasting.
- Implement role-based admin dashboards and dataset approval workflows.
- Add Kubernetes manifests or Helm charts for cloud deployment.
- Add persistent storage for dataset uploads and dataset versioning.
