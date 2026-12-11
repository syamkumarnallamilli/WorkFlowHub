# 09 — API Reference
Generated from the controllers (`**/*Controller.java`); request/response bodies are the DTO records in each module's `dto/` package. Successful responses are bare DTOs (no `{success,data}` envelope).

**Error shape** (`ApiErrorResponse`): `{ "success": false, "code": "...", "message": "...", "fieldErrors": {"field":"message"} | null, "timestamp": "..." }`.
Status codes: 400 validation/business, 401 unauthenticated or bad credentials, 403 forbidden, 404 not found / not visible, 405, 409 conflict or stale version, 500 unexpected.

**Pagination:** paged endpoints return `{ content, page (0-based), size, totalElements, totalPages }`; `size` is capped at 100.

## AuthController

| Method | Path | Handler | Returns |
|---|---|---|---|
| POST | `/api/auth/register` | `register` | `AuthResponse` |
| POST | `/api/auth/verify-email` | `verifyEmail` | `UserResponse` |
| POST | `/api/auth/resend-verification` | `resendVerification` | `Void` |
| POST | `/api/auth/login` | `login` | `AuthResponse` |
| POST | `/api/auth/organizations/{organizationId}/select` | `selectOrganization` | `AuthResponse` |
| POST | `/api/auth/refresh` | `refresh` | `AuthResponse` |
| POST | `/api/auth/logout` | `logout` | `Void` |
| GET | `/api/auth/me` | `me` | `UserResponse` |

## PasswordResetController _(new in this work, 🔍 unverified)_

| Method | Path | Handler | Returns |
|---|---|---|---|
| POST | `/api/auth/forgot-password` | `forgotPassword` | `Void` |
| POST | `/api/auth/reset-password` | `resetPassword` | `Void` |

## CsrfController

| Method | Path | Handler | Returns |
|---|---|---|---|
| GET | `/api/csrf` | `csrf` | `—` |

## EmployeeProfileController

| Method | Path | Handler | Returns |
|---|---|---|---|
| GET | `/api/employees/me/profile` | `getMyProfile` | `EmployeeProfileResponse` |
| PUT | `/api/employees/me/profile` | `updateMyProfile` | `EmployeeProfileResponse` |
| GET | `/api/employees` | `getEmployees` | `List<EmployeeProfileResponse>` |
| GET | `/api/employees/{userId}` | `getEmployee` | `EmployeeProfileResponse` |
| PUT | `/api/employees/{userId}/profile` | `updateEmployee` | `EmployeeProfileResponse` |

## NotificationController _(new in this work, 🔍 unverified)_

| Method | Path | Handler | Returns |
|---|---|---|---|
| GET | `/api/notifications` | `list` | `PagedResponse<NotificationResponse>` |
| GET | `/api/notifications/unread-count` | `unreadCount` | `Map<String, Long>` |
| PATCH | `/api/notifications/{notificationId}/read` | `markRead` | `Void` |
| POST | `/api/notifications/read-all` | `markAllRead` | `Map<String, Integer>` |

## OrganizationController

| Method | Path | Handler | Returns |
|---|---|---|---|
| POST | `/api/organizations` | `createOrganization` | `OrganizationResponse` |
| GET | `/api/organizations` | `getMyOrganizations` | `List<OrganizationResponse>` |
| GET | `/api/organizations/{organizationId}` | `getOrganization` | `OrganizationResponse` |
| PUT | `/api/organizations/{organizationId}` | `updateOrganization` | `OrganizationResponse` |
| PATCH | `/api/organizations/{organizationId}` | `patchOrganization` | `OrganizationResponse` |

## OrganizationMemberController

| Method | Path | Handler | Returns |
|---|---|---|---|
| GET | `/api/organizations/{organizationId}/members` | `getOrganizationMembers` | `—` |
| GET | `/api/organizations/{organizationId}/members/{memberUserId}` | `getOrganizationMember` | `—` |
| PATCH | `/api/organizations/{organizationId}/members/{memberUserId}/role` | `updateMemberRole` | `—` |
| DELETE | `/api/organizations/{organizationId}/members/{memberUserId}` | `removeMember` | `Void` |

## OrganizationInvitationController

| Method | Path | Handler | Returns |
|---|---|---|---|
| POST | `/api/organizations/{organizationId}/invitations` | `createInvitation` | `—` |
| GET | `/api/organizations/{organizationId}/invitations` | `getOrganizationInvitations` | `—` |
| GET | `/api/invitations/{token}` | `previewInvitation` | `—` |
| POST | `/api/invitations/{token}/accept` | `acceptInvitation` | `Void` |
| POST | `/api/invitations/{token}/reject` | `rejectInvitation` | `Void` |
| DELETE | `/api/organizations/{organizationId}/invitations/{invitationId}` | `revokeInvitation` | `Void` |

## ProjectController

| Method | Path | Handler | Returns |
|---|---|---|---|
| POST | `/api/projects` | `createProject` | `ProjectResponse` |
| GET | `/api/projects` | `getProjects` | `List<ProjectResponse>` |
| GET | `/api/projects/{projectId}` | `getProject` | `ProjectResponse` |
| GET | `/api/projects/{projectId}/overview` | `getProjectOverview` | `ProjectOverviewResponse` |
| PUT | `/api/projects/{projectId}` | `updateProject` | `ProjectResponse` |
| PATCH | `/api/projects/{projectId}` | `patchProject` | `ProjectResponse` |
| DELETE | `/api/projects/{projectId}` | `deleteProject` | `Void` |

## ProjectMemberController

| Method | Path | Handler | Returns |
|---|---|---|---|
| POST | `/api/projects/{projectId}/members` | `addMember` | `ProjectMemberResponse` |
| GET | `/api/projects/{projectId}/members` | `getMembers` | `List<ProjectMemberResponse>` |
| DELETE | `/api/projects/{projectId}/members/{userId}` | `removeMember` | `Void` |

## ProjectTeamController

| Method | Path | Handler | Returns |
|---|---|---|---|
| POST | `/api/projects/{projectId}/teams` | `addTeam` | `ProjectTeamResponse` |
| GET | `/api/projects/{projectId}/teams` | `getTeams` | `List<ProjectTeamResponse>` |
| DELETE | `/api/projects/{projectId}/teams/{teamId}` | `removeTeam` | `Void` |

## CommentController _(new in this work, 🔍 unverified)_

| Method | Path | Handler | Returns |
|---|---|---|---|
| GET | `/api/projects/{projectId}/tasks/{taskId}/comments` | `getComments` | `PagedResponse<CommentResponse>` |
| POST | `/api/projects/{projectId}/tasks/{taskId}/comments` | `addComment` | `CommentResponse` |
| PUT | `/api/projects/{projectId}/tasks/{taskId}/comments/{commentId}` | `updateComment` | `CommentResponse` |
| DELETE | `/api/projects/{projectId}/tasks/{taskId}/comments/{commentId}` | `deleteComment` | `Void` |

## MyTasksController _(new in this work, 🔍 unverified)_

| Method | Path | Handler | Returns |
|---|---|---|---|
| GET | `/api/tasks/mine` | `myTasks` | `PagedResponse<TaskResponse>` |

## TaskController

| Method | Path | Handler | Returns |
|---|---|---|---|
| POST | `/api/projects/{projectId}/tasks` | `createTask` | `TaskResponse` |
| GET | `/api/projects/{projectId}/tasks` | `getTasks` | `List<TaskResponse>` |
| GET | `/api/projects/{projectId}/tasks/page` | `getTasksPage` | `PagedResponse<TaskResponse>` |
| GET | `/api/projects/{projectId}/tasks/{taskId}` | `getTask` | `TaskResponse` |
| PUT | `/api/projects/{projectId}/tasks/{taskId}` | `updateTask` | `TaskResponse` |
| PATCH | `/api/projects/{projectId}/tasks/{taskId}` | `patchTask` | `TaskResponse` |
| PATCH | `/api/projects/{projectId}/tasks/{taskId}/assignee` | `assignTask` | `TaskResponse` |
| DELETE | `/api/projects/{projectId}/tasks/{taskId}` | `deleteTask` | `Void` |

## TeamController

| Method | Path | Handler | Returns |
|---|---|---|---|
| POST | `/api/teams` | `createTeam` | `TeamResponse` |
| GET | `/api/teams` | `getTeams` | `List<TeamResponse>` |
| GET | `/api/teams/{teamId}` | `getTeam` | `TeamResponse` |
| PUT | `/api/teams/{teamId}` | `updateTeam` | `TeamResponse` |
| PATCH | `/api/teams/{teamId}/activate` | `activateTeam` | `TeamResponse` |
| PATCH | `/api/teams/{teamId}/deactivate` | `deactivateTeam` | `TeamResponse` |

## TeamMemberController

| Method | Path | Handler | Returns |
|---|---|---|---|
| POST | `/api/teams/{teamId}/members` | `addMember` | `TeamMemberResponse` |
| GET | `/api/teams/{teamId}/members` | `getMembers` | `List<TeamMemberResponse>` |
| DELETE | `/api/teams/{teamId}/members/{userId}` | `removeMember` | `Void` |

## Notable contracts
- `PATCH /api/projects/{projectId}/tasks/{taskId}` accepts `status`, `title`, `description`, `priority`, `dueDate` and an optional `version`; a stale `version` → 409 `TASK_VERSION_CONFLICT`; an illegal move → 409 `INVALID_TASK_STATUS_TRANSITION`.
- `POST /api/auth/refresh` returns a user-level token (no organization); call `POST /api/auth/organizations/{id}/select` again.
- `POST /api/auth/forgot-password` always returns 204 (no account enumeration).
