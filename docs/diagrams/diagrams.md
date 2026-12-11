# Diagrams
Status labels: **[Implemented]**, **[Partial]**, **[Planned]**. All diagrams are Mermaid.

## 1. High-level system architecture [Implemented; Mongo/Redis/WebSocket Planned]
```mermaid
flowchart LR
  B[Browser] --> N[Next.js] --> API[Spring Boot] --> M[(MySQL)]
  API -.-> X[(MongoDB / Redis / WebSocket — Planned)]
```
## 2. Frontend/backend communication [Implemented]
```mermaid
sequenceDiagram
  participant UI as React page
  participant Q as TanStack Query
  participant C as apiClient
  participant A as API
  UI->>Q: useQuery(key, fn)
  Q->>C: apiClient(endpoint)
  C->>A: fetch + Bearer
  A-->>C: DTO or ApiErrorResponse
  C-->>Q: data or ApiError
  Q-->>UI: isPending / isError / data
```
## 3. Backend module architecture [Implemented]
See 06-module-architecture.md.
## 4. Authentication flow [Implemented]
```mermaid
sequenceDiagram
  Browser->>API: register
  API-->>Browser: OTP in console (email stub)
  Browser->>API: verify-email
  Browser->>API: login
  API-->>Browser: access token + refresh cookie
```
## 5. Refresh-token flow [Implemented]
```mermaid
sequenceDiagram
  Browser->>API: call with expired token
  API-->>Browser: 401
  Browser->>API: refresh (cookie + CSRF)
  API-->>Browser: new token, rotated refresh cookie
  Browser->>API: select organization
  Browser->>API: retry original call
```
## 6. Organization onboarding flow [Implemented]
```mermaid
flowchart TD
  L[Login] --> O{Has organizations?}
  O -- no --> C[Create organization + primary location]
  O -- yes --> S[Choose organization]
  C --> SEL[Select organization -> org token]
  S --> SEL --> W[Workspace overview]
```
## 7. Invitation lifecycle [Implemented]
```mermaid
stateDiagram-v2
  [*] --> PENDING: admin invites
  PENDING --> ACCEPTED: invitee accepts
  PENDING --> REJECTED: invitee declines
  PENDING --> REVOKED: admin revokes
  PENDING --> EXPIRED: time passes
```
## 8. Multi-tenant authorization flow [Implemented, untested]
```mermaid
flowchart TD
  A[Request + JWT] --> B[Resolve org from token]
  B --> C[Load membership from DB]
  C -- not ACTIVE --> X[403]
  C --> D[Role check]
  D --> E[Project membership check]
  E --> F[Business rules]
  F --> G[(MySQL, filtered by organizationId)]
```
## 9. Organization / team / project membership relationships [Implemented]
```mermaid
flowchart LR
  ORG[Organization] --> OM[OrganizationMember]
  ORG --> T[Team] --> TM[TeamMember]
  ORG --> P[Project] --> PM[ProjectMember]
  P --> PT[ProjectTeam] --> T
  OM -. eligibility .-> TM
  OM -. eligibility .-> PM
```
## 10. Employee profile relationships [Implemented]
```mermaid
erDiagram
  USER ||--o{ ORGANIZATION_MEMBER : has
  ORGANIZATION ||--o{ ORGANIZATION_MEMBER : has
  ORGANIZATION_MEMBER ||--o| EMPLOYEE_PROFILE : "1:1"
  EMPLOYEE_PROFILE ||--o{ SKILL_VALUE : "embedded collection"
```
## 11. Project-team versus project-member [Implemented]
```mermaid
flowchart TD
  Team[Backend Team: Rahul, Priya, Arjun] -->|ProjectTeam| ProjA[Project A]
  Rahul -->|ProjectMember| ProjA
  Priya -->|ProjectMember| ProjA
  Arjun -. not a member .-> ProjA
```
## 12. Task assignment flow [Implemented, untested]
```mermaid
flowchart TD
  R[Assign request] --> M{Manager or admin?}
  M -- no --> F1[403]
  M -- yes --> U{Assignee active org member?}
  U -- no --> F2[400]
  U -- yes --> P{Explicit ProjectMember?}
  P -- no --> F3[403]
  P -- yes --> S[Save + notify assignee]
```
## 13. Task lifecycle [Implemented]
```mermaid
stateDiagram-v2
  [*] --> TODO
  TODO --> IN_PROGRESS
  TODO --> CANCELLED: manager
  IN_PROGRESS --> TODO
  IN_PROGRESS --> IN_REVIEW
  IN_PROGRESS --> DONE
  IN_PROGRESS --> CANCELLED: manager
  IN_REVIEW --> IN_PROGRESS
  IN_REVIEW --> DONE
  IN_REVIEW --> CANCELLED: manager
  DONE --> IN_PROGRESS: reopen (manager)
  CANCELLED --> TODO: reopen (manager)
```
## 14. Comment and notification flow [Implemented, untested]
```mermaid
sequenceDiagram
  User->>API: POST comment
  API->>TaskService: getTask (access gate)
  API->>DB: save comment
  API->>DB: notification for assignee and creator (not author)
  Other->>API: GET unread-count (poll 60s)
```
## 15. Activity/audit event flow [Planned]
```mermaid
flowchart LR
  S[Service transaction] -.->|domain event| Q[Outbox] -.-> M[(MongoDB activity)]
```
## 16. Database ER diagram [Implemented]
See 08-entity-relationships.md.
## 17. API request lifecycle [Implemented]
```mermaid
flowchart LR
  Req --> CORS --> CSRF[CSRF rules] --> JWT[JWT filter] --> Ctl[Controller + validation] --> Svc[Service + authorization] --> Repo --> DB[(MySQL)]
  Svc --> Resp[DTO]
```
## 18. Error-handling flow [Implemented]
See 13-error-handling.md.
## 19. CI/CD pipeline [Files written, not executed]
```mermaid
flowchart LR
  PR --> backend[mvn verify] & frontend[tsc, vitest, build] --> docker[docker build]
```
## 20. End-to-end deployment architecture [Planned]
```mermaid
flowchart LR
  User --> TLS[TLS proxy] --> FE[Next.js] & API[Spring Boot] --> DB[(MySQL)]
```
