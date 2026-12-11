# Insurance Enrolment – Backend

Spring Boot 3 (Java 21) REST API with MongoDB and JWT authentication for the insurance policy enrolment app
(frontend: `agent-sandbox-frontend`).

## Run locally

```bash
docker compose up -d          # MongoDB 7 on localhost:27017 (see docker-compose.yml, .env.example)
mvn spring-boot:run           # API on http://localhost:8080
mvn test                      # unit tests (no database required)
```

A demo account is seeded on startup: `demo@example.com` / `Password123!` (disable with `SEED_DEMO_USER=false`).

## Configuration (environment variables)

| Variable | Default | Purpose |
|---|---|---|
| `MONGODB_URI` | `mongodb://insurance:insurance@localhost:27017/insurance?authSource=admin` | Database |
| `JWT_SECRET` | dev-only value | HS256 key, ≥ 32 bytes. **Set this outside local dev.** |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | Comma-separated origins |
| `SEED_DEMO_USER` | `true` | Create the demo user |

The Compose file reads `MONGO_USER`, `MONGO_PASSWORD`, `MONGO_DB` from a `.env` file (copy `.env.example`).
If you change them, change `MONGODB_URI` to match.

## API

All endpoints except login/register need `Authorization: Bearer <token>`.

| Method | Path | Notes |
|---|---|---|
| POST | `/api/auth/register` | `{fullName, email, password}` → `{token, email, fullName}` |
| POST | `/api/auth/login` | `{email, password}` |
| POST | `/api/auth/logout` | revokes the token (in-memory denylist) |
| GET | `/api/plans` | plan catalogue |
| GET | `/api/enrollment` | current user's enrolment (empty draft if new) |
| PUT | `/api/enrollment/personal-info` | |
| PUT | `/api/enrollment/coverage` | returns the computed `monthlyPremium` |
| PUT | `/api/enrollment/beneficiaries` | shares must total 100% |
| POST | `/api/enrollment/submit` | returns `confirmationNumber`; idempotent; locks the enrolment |

Errors: `{status, message, fieldErrors}`.
