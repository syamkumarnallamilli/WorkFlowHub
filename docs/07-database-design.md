# 07 — Database Design
Source: entity classes (`**/entity/*.java`). Schema is currently produced by Hibernate (`JPA_DDL_AUTO`, default `update`). **No migration scripts exist yet.**

| Table | Entity | Foreign keys (field→entity) | Unique constraints | Locking |
|---|---|---|---|---|
| `refresh_tokens` | RefreshToken | user→User | — |  |
| `employee_profiles` | EmployeeProfile | organization_member (1:1) | — |  |
| `notifications` | Notification | user→User | — |  |
| `organizations` | Organization | — | — |  |
| `organization_locations` | OrganizationLocation | organization→Organization | — |  |
| `organization_members` | OrganizationMember | organization→Organization, user→User | (organization_id,user_id) |  |
| `organization_invitations` | OrganizationInvitation | organization→Organization, invitedBy→User | — |  |
| `projects` | Project | organization→Organization, createdBy→User | — |  |
| `project_members` | ProjectMember | project→Project, user→User | (project_id,user_id) |  |
| `project_teams` | ProjectTeam | project→Project, team→Team | (project_id,team_id) |  |
| `comments` | Comment | task→Task, user→User | — |  |
| `tasks` | Task | project→Project, organization→Organization, createdBy→User, assignedToUser→User | — | @Version |
| `teams` | Team | organization→Organization, createdBy→User | (organization_id,name); (organization_id,team_key) |  |
| `team_members` | TeamMember | team→Team, user→User | (team_id,user_id) |  |
| `users` | User | — | — |  |
| `verification_tokens` | VerificationToken | user→User | — |  |

`BaseEntity` supplies `id`, `created_at`, `updated_at`.

## Tenant ownership
`organizations` is the tenant. `projects`, `teams`, `tasks`, `organization_members`, `organization_invitations`, `organization_locations` carry `organization_id`. `comments` belong to a task (tenant via the task). `notifications` belong to a user (not tenant-scoped).

## Invariants enforced by the database
One membership per (organization, user); one team name and key per organization; one ProjectMember per (project, user); one ProjectTeam per (project, team); one TeamMember per (team, user). Races past service checks surface as HTTP 409 `DATA_INTEGRITY_VIOLATION`.

## Gaps
- No Flyway/Liquibase baseline (owner decision pending; Boot 4 starter compatibility must be confirmed first).
- Index review against real query plans not done.
- Hibernate-generated DDL has not been exported and reviewed in this audit.
