# 05 — System Architecture
Modular monolith. MySQL is authoritative. MongoDB, Redis and WebSocket are **not** used yet (starters exist in the pom only).

```mermaid
flowchart LR
  U[Browser] --> FE[Next.js frontend<br/>Implemented]
  FE -->|JSON + Bearer| API[Spring Boot API<br/>Implemented]
  FE -.->|HttpOnly refresh cookie + CSRF| API
  API --> DB[(MySQL<br/>Implemented)]
  API -.-> MG[(MongoDB activity log<br/>Planned)]
  API -.-> RD[(Redis<br/>Planned)]
  API -.-> WS[WebSocket<br/>Planned]
```

## Frontend structure
`src/app` (route groups `(public)`, `(onboarding)`, `(workspace)`), `src/features/<domain>` (API modules and domain components), `src/components` (design system), `src/lib/api/Client.ts` (single API client), `src/lib/auth/session.ts` (in-memory session store).

## Backend structure
`com.workflowhub.backend`: `auth`, `user`, `verification`, `organisation` (+ `invitation`), `employee`, `team`, `project`, `task`, `notification`, `common`, `config`. Controllers → services (interface + impl) → repositories; DTOs at the boundary; `GlobalExceptionHandler` for errors.
