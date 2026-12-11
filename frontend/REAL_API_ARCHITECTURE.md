# WorkFlowHub frontend — real API architecture

This version removes the mock API mode from application data flows and connects the existing UI to the supplied Spring Boot REST controllers.

## Layers

- `lib/api/client.ts` — one HTTP client, JSON handling, credentials, bearer token injection, centralized 401 → refresh → retry.
- `lib/api/session.ts` — access token/user session storage. Refresh token remains HttpOnly in the browser cookie created by Spring Boot.
- `lib/api/modules/*` — typed endpoint functions grouped by backend domain.
- `lib/api/index.ts` — single barrel import for all API modules.
- `lib/api/keys.ts` — TanStack Query cache-key factory.
- `hooks/use-workflowhub.ts` — reusable TanStack Query queries and `useMutation` commands with cache invalidation and Sonner toasts.
- `components/app-shell.tsx` — real current-user and organization data, real organization-context switching, real logout.

## Backend endpoints wired

### Auth
- POST `/api/auth/register`
- POST `/api/auth/verify-email`
- POST `/api/auth/resend-verification`
- POST `/api/auth/login`
- POST `/api/auth/organizations/{organizationId}/select`
- POST `/api/auth/refresh`
- POST `/api/auth/logout`
- GET `/api/auth/me`

### Organizations
- POST `/api/organizations`
- GET `/api/organizations`
- GET `/api/organizations/{organizationId}`
- PUT `/api/organizations/{organizationId}`
- PATCH `/api/organizations/{organizationId}`

### Organization members
- GET `/api/organizations/{organizationId}/members`
- GET `/api/organizations/{organizationId}/members/{memberUserId}`
- PATCH `/api/organizations/{organizationId}/members/{memberUserId}/role`
- DELETE `/api/organizations/{organizationId}/members/{memberUserId}`

### Invitations
- POST `/api/organizations/{organizationId}/invitations`
- GET `/api/organizations/{organizationId}/invitations`
- GET `/api/invitations/{token}`
- POST `/api/invitations/{token}/accept`
- POST `/api/invitations/{token}/reject`
- DELETE `/api/organizations/{organizationId}/invitations/{invitationId}`

### Projects
- POST `/api/projects`
- GET `/api/projects`
- GET `/api/projects/{projectId}`
- GET `/api/projects/{projectId}/overview`
- PUT `/api/projects/{projectId}`
- PATCH `/api/projects/{projectId}`
- DELETE `/api/projects/{projectId}`

### Project members / teams
- POST/GET/DELETE `/api/projects/{projectId}/members`
- POST/GET/DELETE `/api/projects/{projectId}/teams`

### Tasks
- POST/GET `/api/projects/{projectId}/tasks`
- GET/PUT/PATCH/DELETE `/api/projects/{projectId}/tasks/{taskId}`
- PATCH `/api/projects/{projectId}/tasks/{taskId}/assignee`

### Teams
- POST/GET `/api/teams`
- GET/PUT `/api/teams/{teamId}`
- PATCH `/api/teams/{teamId}/activate`
- PATCH `/api/teams/{teamId}/deactivate`

### Team members
- POST/GET/DELETE `/api/teams/{teamId}/members`

### Employees
- GET/PUT `/api/employees/me/profile`
- GET `/api/employees`
- GET `/api/employees/{userId}`
- PUT `/api/employees/{userId}/profile`

### Backend test endpoint
- GET `/api/test-api`

## Important backend constraint
The supplied backend does not expose REST controllers for notifications, comments, activity, or platform administration. The frontend therefore does **not** fabricate records for those areas. Their screens show an empty/unavailable state until real controllers are added.

## Authentication flow

1. Register creates only the user.
2. Verify email returns `UserResponse`, not an access token.
3. Therefore the frontend sends the user back to login after verification.
4. Login stores the access token and receives organization contexts.
5. If there is exactly one organization, frontend calls `/api/auth/organizations/{id}/select` to obtain the organization-context access token.
6. If there are multiple organizations, frontend shows `/select-organization` and calls the same endpoint after selection.
7. Refresh token stays in the Spring Boot `workflowhub_refresh` HttpOnly cookie.
8. API client automatically attempts refresh once after a 401 and retries the original request.
