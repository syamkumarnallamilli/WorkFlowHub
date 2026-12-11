# 11 — Multi-tenant Security
1. Authenticate (JWT) → 2. resolve the organization from the token → 3. verify **active** membership in the database → 4. check role → 5. check project membership for project-scoped resources → 6. apply business rules.

Mechanisms: repositories are queried with `organizationId` (`findByIdAndOrganizationId`); comments call `TaskService.getTask` first; other tenants' resources respond 404; notifications are filtered by the current user id (another user's id → 404).

## Findings and fixes
| Finding | Status |
|---|---|
| Expired/missing token returned 403 | Fixed: 401 entry point |
| Secrets in archive/config | Externalized; rotate the old ones |
| Assignee eligibility ignored organization status | Fixed |
| `/api/test-api` public | Now authenticated; remove before production |
| Refresh cookie `Secure` hard-coded false | Configurable; `SameSite` still default |
| Org-token not invalidated if a member is removed mid-token | Mitigated by per-request DB membership check 🔍 |

## Not yet tested
Cross-tenant tests for every route (IDOR matrix), brute-force/rate limiting (Redis planned), WebSocket authorization (not built).
