# 08 — Entity Relationships
```mermaid
erDiagram
  USERS ||--o{ ORGANIZATION_MEMBERS : "belongs via"
  ORGANIZATIONS ||--o{ ORGANIZATION_MEMBERS : has
  ORGANIZATION_MEMBERS ||--o| EMPLOYEE_PROFILES : "has profile"
  ORGANIZATIONS ||--o{ ORGANIZATION_LOCATIONS : has
  ORGANIZATIONS ||--o{ ORGANIZATION_INVITATIONS : issues
  ORGANIZATIONS ||--o{ TEAMS : owns
  ORGANIZATIONS ||--o{ PROJECTS : owns
  TEAMS ||--o{ TEAM_MEMBERS : has
  USERS ||--o{ TEAM_MEMBERS : joins
  PROJECTS ||--o{ PROJECT_TEAMS : "involves"
  TEAMS ||--o{ PROJECT_TEAMS : "participates"
  PROJECTS ||--o{ PROJECT_MEMBERS : has
  USERS ||--o{ PROJECT_MEMBERS : "explicitly added"
  PROJECTS ||--o{ TASKS : contains
  USERS ||--o{ TASKS : "assigned / created"
  TASKS ||--o{ COMMENTS : has
  USERS ||--o{ COMMENTS : writes
  USERS ||--o{ NOTIFICATIONS : receives
  USERS ||--o{ REFRESH_TOKENS : holds
  USERS ||--o{ VERIFICATION_TOKENS : "OTP for"
```
`PROJECT_TEAMS` and `PROJECT_MEMBERS` are independent: a team on a project implies **no** members.
