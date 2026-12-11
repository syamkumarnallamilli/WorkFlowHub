# 00 — Existing Project Audit

**Date:** 19 November 2026
**Inputs:** `backend__7_.zip`, `src__3_.zip`, master documentation (Product Direction + Agent Prompt, 2026-11-19), October 31 backend audit.
**Method:** static source reading. Backend could not be compiled or run in the audit environment (see *Verification limits*).

## 1. Verification limits (read first)

| Item | Status |
|---|---|
| Backend compiled / unit tests run | **No.** The environment has no Maven access (Maven Central blocked) and the project needs JDK 25 + Spring Boot 4.1.1. Only a parse-level `javac` check (no syntax errors) was possible. |
| Backend run against MySQL | **No.** |
| Frontend typecheck / production build / unit tests | **Yes**, in a scratch project (see §8). The upload contains only `src/`; `package.json`, `tsconfig.json`, `next.config`, `postcss.config` were **not supplied**. Dependency versions used for verification (Next 16.4, React 19.3, Tailwind 4, TanStack Query 5) were inferred from imports. |
| End-to-end journey (browser ↔ API ↔ DB) | **No.** |

## 2. Backend inventory (135 Java files, `com.workflowhub.backend`)

Modules: `auth` (JWT, refresh rotation, OTP verification), `organisation` (+ `invitation`), `employee`, `team`, `project` (members, project-teams), `task`, `notification` (entities/repository only), `verification`, `common`, `config`.
Stack: Spring Boot 4.1.1, Java 25, MySQL, JJWT 0.12.6, springdoc 2.8.13; Mongo/Redis starters present but unused.
Tests: one `contextLoads` test.
Migrations: none (`ddl-auto=update`).

## 3. Frontend inventory (`src/`, ~5,000 lines)

Next.js App Router with route groups `(public)`, `(onboarding)`, `(workspace)`; a UI kit (Button, Surface, Dialog, Tabs, DataTable…), project/task presentation components.
**Before this work:** 0 real API calls; login/register/verify/organizations/invitations pages were 6-line stubs; workspace pages (overview, projects, tasks) render data from `src/mocks/*`; `AppShell` (sidebar/topbar) wrapped every route including login.

## 4. Findings

### Critical
| # | Finding | Evidence | Status |
|---|---|---|---|
| C1 | **Secrets in the delivered archive.** `.env` shipped inside the zip; `application.properties` held a literal DB password and JWT secret. | `.env`, `application.properties` (values deliberately not reproduced) | Properties now env-driven; `.env.example` added. **You must rotate the DB password and JWT secret** and stop distributing `.env`/`target/`. |
| C2 | **Frontend API client could not talk to the backend.** Client required `{success,data}` envelope and `FieldError[]`; backend returns bare DTOs and `fieldErrors` as a map. Every successful response would have been treated as an error. | `lib/api/Client.ts` vs `TaskController`, `ApiErrorResponse` | Fixed (rewritten to real contract). |
| C3 | **Corrupted file broke the build:** `auth/create-organization/page.tsx` was minified/truncated, imported non-existent modules (`@/lib/mock/data`, `@/lib/api/services`, `sonner`), contained mock mode and hard-coded "Nova Labs" data, and routed to a non-existent `/app/{id}/dashboard`. 14 TypeScript errors. | baseline `tsc` | Replaced with a real implementation. |
| C4 | **Unauthenticated/expired token → HTTP 403 instead of 401.** No `authenticationEntryPoint`; JWT filter silently continues. A client cannot distinguish "refresh me" from "not allowed". | `SecurityConfig`, `JwtAuthenticationFilter` | Fixed (401 entry point). |

### High
| # | Finding | Status |
|---|---|---|
| H1 | **Many client errors returned HTTP 500**: `IllegalArgumentException` (thrown by task service for empty title etc.), malformed JSON / bad enum, non-numeric path IDs, unknown routes (`NoResourceFoundException`), DB unique-constraint races all fell to the catch-all handler. | Fixed (handlers added). |
| H2 | **Wrong HTTP status for 24 business codes** (default 400): `INVALID_CREDENTIALS`, `USERNAME_ALREADY_EXISTS`, `PROJECT_MEMBER_ALREADY_EXISTS`, `PROJECT_TEAM_ALREADY_EXISTS`, `ACCOUNT_SUSPENDED`, `USER_NOT_FOUND`, … | Fixed for the 14 where the correct status is unambiguous; the remaining validation-style codes intentionally stay 400. |
| H3 | **Task assignment checked ProjectMember only**, not active organization membership. A removed/suspended member who still has a `ProjectMember` row could be assigned. Violates the fixed domain rule. | Fixed (`assignTask`). Note: removing an org member does not clear their ProjectMember rows or unassign tasks — **open**. |
| H4 | **Optimistic locking is ineffective for client edits.** `@Version` only protects within one load/save; `UpdateTaskRequest` carried no version, so a stale browser form silently overwrites. | Fixed additively (optional `version` → 409 `TASK_VERSION_CONFLICT`). Clients should always send it. |
| H5 | **Refresh cookie `Secure` hard-coded `false`**; `COOKIE_SECURE` in `.env` was never read. | Fixed (`app.cookie.secure`). `SameSite` still unset (browser default Lax) — cross-site production deployments need `SameSite=None; Secure` or same-site hosting. **Open.** |
| H6 | **Task status changes required MANAGER/ORG_ADMIN**, so an assignee could not update progress on their own task. No status-transition rules existed; `validateDueDate` was empty. | **Implemented with default rules awaiting your confirmation** (§7): transition table, assignee may change status only, cancel/reopen managers only, past due dates rejected when the value changes. |
| H7 | **Refresh returns a user-level token (no organization).** After any refresh the client must call select-organization again. | Handled in the new frontend client. |

### Medium
- Task listing now has a bounded paginated endpoint (`GET /api/projects/{id}/tasks/page`, size ≤ 100). The old `List` endpoint remains. Projects, teams, employees, members and invitations lists are still unbounded. **Partly open.**
- No migrations (Flyway/Liquibase); `ddl-auto=update` is the default (now overridable via `JPA_DDL_AUTO`). **Open.**
- CORS origin was hard-coded to `http://localhost:3000` (now `CORS_ALLOWED_ORIGINS`).
- `/api/test-api` was publicly reachable (now requires authentication; remove before production).
- CSRF is ignored for `/api/organizations/**`, `/api/projects/**` etc. on the basis that they use Bearer tokens — acceptable *only* because no cookie authenticates them. Do not add cookie auth to those routes.
- Hard-delete of tasks; no archive state.
- `target/` compiled classes present in the archive.
- DEBUG Spring Security logging and SQL logging were enabled by default (now off/INFO by default).
- Package spelling `organisation` vs documentation `organization`.

### Frontend gaps (still open after this phase)
- **Done in this phase:** overview, projects list/create, project detail with paginated tasks, task create and status change, organization switcher, user menu/sign-out, invitation preview/accept/decline (`/invitations/[token]`). Mock-bound `src/mocks/*`, `features/task/*`, `ProjectHeader/Metrics/Navigation` are now unreferenced; delete after review.
- **Also done (second pass):** Members page (list, invite by email, revoke), Teams list/create, team detail (add/remove members, activate/deactivate, confirmations), project Members and Teams panels (teams never auto-add people), task assignment, reusable ConfirmDialog/SelectField.
- **Still missing:** employee profile screens (`/api/employees/**` unused), organization settings, org-member role change/removal UI, notifications, comments, activity, forgot/reset password (no backend endpoint), My Work and cross-project Tasks (need endpoints). Sidebar shows these as disabled "Soon" items.
- No responsive/accessibility verification at the seven required widths has been performed.

## 5. Domain model conformance

| Rule | Evidence | Verdict |
|---|---|---|
| Team added to project does not enrol members | `ProjectTeamServiceImpl` read for relationship only; no member copy observed | Consistent (not tested) |
| Assignee needs active org membership + explicit ProjectMember | Was missing the first half | Fixed |
| Platform Admin not an org role | `platformRole` on User; `OrganizationRole` = ORG_ADMIN/MANAGER/MEMBER | Consistent |
| EmployeeProfile attached to OrganizationMember | Not re-verified in this phase | Unverified |
| `Project.updatedBy` not added | Not present in controllers/DTOs read | Consistent (partial check) |
| `OrganizationLocation` preserved | Used by create-organization contract | Consistent |

## 6. Document ↔ code discrepancies to reconcile (append to master doc)
Routes are `/api/...` not `/api/v1/...`; tasks nested under projects; invitation status includes `REJECTED`; notification type naming; project status enum names; `username` and Team/EmployeeProfile tables missing from section 8; invitation by account identifier not implemented (email only).

## 7. Decisions — defaults applied, please confirm or change
1. **Task status model (applied):** TODO→IN_PROGRESS/CANCELLED; IN_PROGRESS→TODO/IN_REVIEW/DONE/CANCELLED; IN_REVIEW→IN_PROGRESS/DONE/CANCELLED; DONE→IN_PROGRESS; CANCELLED→TODO. Invalid → 409 `INVALID_TASK_STATUS_TRANSITION`.
2. **Who may change status (applied):** the assignee may change *only* status; cancelling and reopening need MANAGER/ORG_ADMIN. Others → 403.
3. **Due-date rule (applied):** a past date is rejected when it is being set or changed; today is allowed; unchanged overdue dates stay editable.
4. **Removing an org/project member who owns tasks (NOT changed):** tasks keep their assignee. Recommended: unassign automatically and notify.
5. **Production hosting:** same-site (cookie `SameSite=Lax` works) or cross-site (needs `SameSite=None`)?
6. Migration tool: Flyway or Liquibase?

## 8. Verification actually performed

| Check | Result |
|---|---|
| `javac` parse check of 135 backend files, before and after edits | No syntax errors (semantic errors from unavailable Spring/Lombok jars ignored — this is **not** a compile) |
| `tsc --noEmit` frontend, original `src` | 14 errors (all in the corrupted page) |
| `tsc --noEmit` frontend, after changes | 0 errors |
| `next build` after changes | Compiled; 10/10 static pages generated; 14 routes |
| `vitest` — `lib/api/Client.test.ts` | 7/7 passed (bearer header, 204, error mapping with fieldErrors, refresh+retry with CSRF header, single-flight refresh for concurrent 401s, failed refresh clears session, no refresh for `auth:false`) |
| `vitest` (jsdom) — API client, task status helper, redirect guard, TextField a11y, TaskList permissions/version-conflict/empty state | 19/19 passed |
| `next build` after project/task/invitation integration | Compiled; static + dynamic routes generated |
| Backend unit/integration/tenant-isolation tests | **None exist; none run** |

## 9. Recommended sequence
1. Rotate secrets; compile and run the backend locally; run the new/changed code.
2. Decide §7 items; implement transition rules + assignee status updates + due-date rule.
3. Add Testcontainers integration tests (tenant isolation on every route, assignment eligibility, invitation lifecycle, refresh rotation).
4. Pagination + Flyway baseline migration; switch `ddl-auto` to `validate`.
5. Frontend: replace mocks with real queries (projects, tasks), then teams/people/invitations screens.
6. Collaboration (comments, notifications) only after the core gates pass.
