# 10 — Authentication and Authorization
## Authentication
```mermaid
sequenceDiagram
  participant B as Browser
  participant A as API
  B->>A: POST /api/auth/login
  A-->>B: access token (15 min, JSON) + refresh cookie (HttpOnly, 7 d)
  B->>A: POST /api/auth/organizations/{id}/select (Bearer)
  A-->>B: org-context access token
  B->>A: GET /api/... (Bearer)
  A-->>B: 401 when the token expired
  B->>A: POST /api/auth/refresh (cookie + X-XSRF-TOKEN)
  A-->>B: new user-level token, refresh token rotated
  B->>A: select organization again, then retry the original call
```
- Access token lives only in memory in the browser; refresh token is an HttpOnly cookie. Refresh and logout are CSRF-protected; Bearer-only routes are CSRF-exempt because no cookie authenticates them.
- Refresh tokens are stored hashed and rotated; reset-password revokes all of a user's refresh tokens.
- OTPs (email verification, password reset) are 6 digits, hashed, expire in 10 minutes, 5 attempts.
- Email delivery is a console stub (`ConsoleEmailService`): **replace before production**.

## Authorization
Roles: `ORG_ADMIN`, `MANAGER`, `MEMBER` per organization. The active organization comes from the access token, never from client input. Services call `OrganizationAuthorizationService`; membership is re-read from the database, so a removed member loses access immediately.

### Authorization checks found in service code (generated)
| Service method | Checks |
|---|---|
| `EmployeeProfileServiceImpl.getMyProfile` | `requireActiveMembership` |
| `EmployeeProfileServiceImpl.updateMyProfile` | `requireActiveMembership` |
| `EmployeeProfileServiceImpl.getEmployees` | `requireActiveMembership` |
| `EmployeeProfileServiceImpl.updateEmployee` | `requireActiveMembership`, `requireOrganizationAdmin` |
| `OrganizationInvitationServiceImpl.createInvitation` | `requireActiveMembershipForOrganization` |
| `OrganizationInvitationServiceImpl.getOrganizationInvitations` | `requireActiveMembershipForOrganization` |
| `OrganizationInvitationServiceImpl.revokeInvitation` | `requireActiveMembershipForOrganization` |
| `OrganizationMemberServiceImpl.getOrganizationMembers` | `requireActiveMembershipForOrganization` |
| `OrganizationMemberServiceImpl.getOrganizationMember` | `requireActiveMembershipForOrganization` |
| `OrganizationMemberServiceImpl.updateMemberRole` | `requireOrganizationAdminForOrganization` |
| `OrganizationMemberServiceImpl.removeMember` | `requireOrganizationAdminForOrganization` |
| `OrganizationServiceImpl.getOrganization` | `requireActiveMembershipForOrganization` |
| `OrganizationServiceImpl.updateOrganization` | `requireOrganizationAdminForOrganization` |
| `OrganizationServiceImpl.patchOrganization` | `requireOrganizationAdminForOrganization` |
| `ProjectMemberServiceImpl.addMember` | `requireCurrentOrganizationId`, `requireManagerOrAdmin` |
| `ProjectMemberServiceImpl.getMembers` | `isManager`, `isOrganizationAdmin`, `requireCurrentOrganizationId` |
| `ProjectMemberServiceImpl.removeMember` | `requireCurrentOrganizationId`, `requireManagerOrAdmin` |
| `ProjectServiceImpl.createProject` | `requireCurrentOrganizationId`, `requireManagerOrAdmin` |
| `ProjectServiceImpl.getProjects` | `requireActiveMembership`, `requireCurrentOrganizationId` |
| `ProjectServiceImpl.getProject` | `requireActiveMembership`, `requireCurrentOrganizationId` |
| `ProjectServiceImpl.getProjectOverview` | `requireActiveMembership`, `requireCurrentOrganizationId`, `requireProjectAccess` |
| `ProjectServiceImpl.updateProject` | `requireCurrentOrganizationId`, `requireManagerOrAdmin` |
| `ProjectServiceImpl.patchProject` | `requireCurrentOrganizationId`, `requireManagerOrAdmin` |
| `ProjectServiceImpl.deleteProject` | `requireCurrentOrganizationId`, `requireOrganizationAdmin` |
| `ProjectTeamServiceImpl.addTeam` | `requireManagerOrAdmin` |
| `ProjectTeamServiceImpl.getTeams` | `isManager`, `isOrganizationAdmin`, `requireActiveMembership` |
| `ProjectTeamServiceImpl.removeTeam` | `requireManagerOrAdmin` |
| `CommentServiceImpl.getComments` | `requireTaskAccess` |
| `CommentServiceImpl.addComment` | `requireTaskAccess` |
| `CommentServiceImpl.updateComment` | `requireComment`, `requireTaskAccess` |
| `CommentServiceImpl.deleteComment` | `isManager`, `isOrganizationAdmin`, `requireComment`, `requireTaskAccess` |
| `TaskServiceImpl.createTask` | `requireCurrentOrganizationId`, `requireManagerOrAdmin` |
| `TaskServiceImpl.getTasks` | `requireActiveMembership`, `requireCurrentOrganizationId`, `requireProjectAccess` |
| `TaskServiceImpl.getTask` | `requireActiveMembership`, `requireCurrentOrganizationId`, `requireProjectAccess` |
| `TaskServiceImpl.updateTask` | `requireCurrentOrganizationId`, `requireManagerOrAdmin`, `requireVersionMatches` |
| `TaskServiceImpl.patchTask` | `isManager`, `isOrganizationAdmin`, `requireActiveMembership`, `requireCurrentOrganizationId`, `requireVersionMatches` |
| `TaskServiceImpl.deleteTask` | `requireCurrentOrganizationId`, `requireOrganizationAdmin` |
| `TeamMemberServiceImpl.addMember` | `requireManagerOrAdmin` |
| `TeamMemberServiceImpl.getMembers` | `requireActiveMembership` |
| `TeamMemberServiceImpl.removeMember` | `requireManagerOrAdmin` |
| `TeamServiceImpl.createTeam` | `requireManagerOrAdmin` |
| `TeamServiceImpl.getTeams` | `requireActiveMembership` |
| `TeamServiceImpl.getTeam` | `requireActiveMembership` |
| `TeamServiceImpl.updateTeam` | `requireManagerOrAdmin` |
| `TeamServiceImpl.activateTeam` | `requireManagerOrAdmin` |
| `TeamServiceImpl.deactivateTeam` | `requireManagerOrAdmin` |

Methods not listed rely on repository scoping by the current organization and/or the task/project access gate. Frontend role checks (`usePermissions`) only hide controls.
