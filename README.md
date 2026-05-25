EcoPulse AI — Backend

This is a minimal Spring Boot backend scaffold for the EcoPulse AI project.

Features included:
- JWT authentication (register/login)
- User entity and JPA repository
- Dataset upload endpoints (store file and metadata)

Run locally (requires Java 11, Maven and a PostgreSQL instance):

1. Start PostgreSQL and set env vars (optional):

```bash
export JDBC_DATABASE_URL=jdbc:postgresql://localhost:5432/ecopulse
export DB_USER=postgres
export DB_PASS=password
export JWT_SECRET=your_secret_here
```

2. From repository root run:

```bash
cd backend
mvn spring-boot:run
```

API endpoints:
- POST /auth/register
- POST /auth/login
- POST /api/datasets/upload (multipart form)
- GET  /api/datasets
- GET  /api/datasets/{id}
- DELETE /api/datasets/{id}

Monitoring:
- Actuator health: `GET /health`
- Prometheus metrics: `GET /actuator/prometheus`
- Grafana dashboard: `http://localhost:3000`
- Alertmanager: `http://localhost:9093`

If you use docker-compose, Grafana is preconfigured to connect to Prometheus and load the EcoPulse backend dashboard automatically.
Alertmanager is also available for alert delivery (replace the webhook in `alertmanager/alertmanager.yml` with a real endpoint).
