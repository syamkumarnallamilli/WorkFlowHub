# 20 — Docker and Deployment

## 1. What it means
Containerising the stack and automating checks.

## 2. Why WorkFlowHub needs it
A fresh developer must start everything with documented commands.

## 3. Real feature where it is used
Compose with MySQL, backend, frontend; CI workflow.

## 4. Source files
- `docker-compose.yml`
- `backend/Dockerfile`
- `frontend/Dockerfile`
- `.github/workflows/ci.yml`

## 5. Code from the project
```yaml
# docker-compose.yml (excerpt)
    image: mysql:8.4
    restart: unless-stopped
    environment:
      MYSQL_DATABASE: ${DB_NAME:-workflowhub}
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD:?set DB_PASSWORD in .env}
    volumes:
      - mysql-data:/var/lib/mysql
    healthcheck:
      test: ["CMD-SHELL", "mysqladmin ping -h 127.0.0.1 -p$$MYSQL_ROOT_PASSWORD --silent"]
      interval: 5s
      timeout: 5s
      retries: 20

```

## 6. How the code works internally
Multi-stage builds keep build tools out of runtime images; the backend waits for MySQL's health check; secrets come from `.env`.

## 7. Common mistakes
- Baking secrets into images.
- Running as root.
- `latest` tags.

## 8. Interview questions
1. Why multi-stage builds?

## 9. Strong model answers
1. Smaller, safer images that contain only what is needed at runtime.

## 10. Practical exercise
Run `docker compose up --build` and register a user. (Not executed in the build environment.)
