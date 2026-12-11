# 01 — Project Setup and Tooling

## 1. What it means
The build tools, configuration and environment variables that let a fresh developer run the system.

## 2. Why WorkFlowHub needs it
A multi-tenant app has secrets (DB password, JWT secret) that must never live in source control, and two codebases that must start together.

## 3. Real feature where it is used
Local start-up, Docker Compose and CI.

## 4. Source files
- `backend/pom.xml`
- `backend/src/main/resources/application.properties`
- `backend/.env.example`
- `docker-compose.yml`
- `.github/workflows/ci.yml`
- `frontend/vitest.config.ts`

## 5. Code from the project
```properties
// backend/src/main/resources/application.properties
spring.datasource.url=jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:workflowhub}
spring.datasource.username=${DB_USERNAME:root}
# Required: startup fails fast if DB_PASSWORD is not provided.
spring.datasource.password=${DB_PASSWORD}

# Development default is "update". Use "validate" (with migrations) outside local development.
spring.jpa.hibernate.ddl-auto=${JPA_DDL_AUTO:update}
spring.jpa.show-sql=${JPA_SHOW_SQL:false}
spring.jpa.properties.hibernate.format_sql=true
```

```properties
// backend/src/main/resources/application.properties
app.cookie.secure=${COOKIE_SECURE:false}
# Comma-separated list of trusted frontend origins.
app.cors.allowed-origins=${CORS_ALLOWED_ORIGINS:http://localhost:3000}
```

## 6. How the code works internally
`${NAME:default}` placeholders are resolved by Spring from environment variables or from a `.env` file loaded with `spring.config.import`. A placeholder without a default (`${DB_PASSWORD}`) makes startup fail fast when the secret is missing.

## 7. Common mistakes
- Committing `.env`.
- Leaving `ddl-auto=update` in production.
- Hard-coding the cookie `Secure` flag (it was `false` in the original code).

## 8. Interview questions
1. Why fail fast on a missing secret?
2. Why is `NEXT_PUBLIC_API_BASE_URL` a build-time value?

## 9. Strong model answers
1. A silent default would let the app run with a guessable secret; failing at startup makes misconfiguration visible before any user is affected.
2. Next.js inlines `NEXT_PUBLIC_*` values into the browser bundle during `next build`, so changing it needs a rebuild.

## 10. Practical exercise
Start the backend with a wrong `JWT_SECRET` removed and read the error; then add it back.
