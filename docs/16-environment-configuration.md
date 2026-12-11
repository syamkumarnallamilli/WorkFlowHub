# 16 — Environment Configuration
| Variable | Used by | Default | Notes |
|---|---|---|---|
| `DB_HOST` `DB_PORT` `DB_NAME` `DB_USERNAME` | backend | localhost / 3306 / workflowhub / root | |
| `DB_PASSWORD` | backend | **required** | startup fails if missing |
| `JWT_SECRET` | backend | **required** | ≥ 32 random bytes |
| `JWT_ACCESS_TOKEN_EXPIRATION` | backend | 900000 ms | |
| `JWT_REFRESH_TOKEN_EXPIRATION` | backend | 604800 s | |
| `COOKIE_SECURE` | backend | false | true over HTTPS |
| `CORS_ALLOWED_ORIGINS` | backend | http://localhost:3000 | comma-separated |
| `JPA_DDL_AUTO` `JPA_SHOW_SQL` `SECURITY_LOG_LEVEL` | backend | update / false / INFO | |
| `NEXT_PUBLIC_API_BASE_URL` | frontend (build time) | http://localhost:8080 | |

Templates: `backend/.env.example`, `frontend/.env.example`, root `.env.example` (Docker). Never commit `.env`.
