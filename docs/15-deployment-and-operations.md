# 15 — Deployment and Operations
```mermaid
flowchart LR
  Dev[git push] --> CI[GitHub Actions CI]
  CI --> B[backend: mvn verify + MySQL service]
  CI --> F[frontend: tsc, vitest, build]
  B --> D[docker build]
  F --> D
  D --> Reg[(Registry)]
  Reg --> Host[Container host]
  Host --> Proxy[TLS reverse proxy]
  Proxy --> FE[frontend :3000]
  Proxy --> API[backend :8080]
  API --> DB[(Managed MySQL)]
```
Files: `docker-compose.yml`, `backend/Dockerfile`, `frontend/Dockerfile`, `.github/workflows/ci.yml` (none executed in the build environment).

## Production checklist
- [ ] Rotate DB password and JWT secret; use a secret manager.
- [ ] `COOKIE_SECURE=true`; decide `SameSite` (same-site hosting keeps Lax; cross-site needs None+Secure).
- [ ] `CORS_ALLOWED_ORIGINS` set to the real origin only.
- [ ] `JPA_DDL_AUTO=validate` after adding migrations.
- [ ] Remove `/api/test-api`; replace `ConsoleEmailService`.
- [ ] Rate limit auth endpoints (login, OTP, forgot-password).
- [ ] Logging level INFO; no SQL logging.
- [ ] Backups for MySQL; health endpoint/monitoring.
