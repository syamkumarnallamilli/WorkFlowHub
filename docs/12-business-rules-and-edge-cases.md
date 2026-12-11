# 12 — Business Rules and Edge-case Matrix
**Verification legend:** ✅ verified by executed check · 🔍 reviewed in source only (backend could not be compiled or run in the build environment) · ⬜ not tested.

For each case: expected HTTP response · database effect · frontend feedback · evidence.

| # | Case | Expected response | DB effect | Frontend | Evidence |
|---|---|---|---|---|---|
| 1 | Duplicate email on register | 409 `EMAIL_ALREADY_EXISTS` | none | Field error on email | 🔍 |
| 2 | Duplicate username | 409 `USERNAME_ALREADY_EXISTS` | none | Field error on username | 🔍 |
| 3 | Wrong password | 401 `INVALID_CREDENTIALS` | none | Alert; no refresh loop (`auth:false`) | ✅ client / 🔍 server |
| 4 | Unverified email login | 400 `EMAIL_NOT_VERIFIED` | none | Redirect to verify page | 🔍 |
| 5 | Wrong/expired OTP, >5 attempts | 400 `INVALID_OTP` / `OTP_EXPIRED` / `OTP_ATTEMPTS_EXCEEDED` | attempt counted | Alert | 🔍 |
| 6 | Forgot password for unknown email | 204 | none | Same screen as success | 🔍 |
| 7 | Reset password success | 204 | hash updated, token used, refresh tokens revoked | Redirect to login | 🔍 |
| 8 | Duplicate organization slug | 409 `ORGANIZATION_SLUG_ALREADY_EXISTS` | none | Field error on slug | 🔍 |
| 9 | Expired / invalid invitation | 400 `INVITATION_EXPIRED` / 404 | none | Message on invitation page | 🔍 |
| 10 | Invitation to existing member | 409 `USER_ALREADY_ORGANIZATION_MEMBER` | none | Alert in dialog | 🔍 |
| 11 | Remove / demote last admin | 409 `LAST_ORGANIZATION_ADMIN` | none | Alert | 🔍 |
| 12 | Duplicate team name/key | 409 | none | Field error | 🔍 |
| 13 | Add inactive team to project | 400 `TEAM_NOT_ACTIVE` | none | Error under select | 🔍 |
| 14 | Add team to project | 201 | one `project_teams` row, **no** `project_members` | List shows team only | 🔍 |
| 15 | Duplicate ProjectMember / ProjectTeam | 409 | none (unique constraint backs it) | Error | 🔍 |
| 16 | Assign non-member of project | 403 | none | Error banner | 🔍 |
| 17 | Assign removed/suspended org member | 400 `USER_ORGANIZATION_MEMBERSHIP_NOT_ACTIVE` | none | Error banner | 🔍 |
| 18 | Illegal status transition (TODO→DONE) | 409 `INVALID_TASK_STATUS_TRANSITION` | none | Error banner | ✅ rule (javac harness + JUnit source) / 🔍 HTTP |
| 19 | Assignee cancels or reopens | 403 | none | Options hidden; server still enforces | ✅ UI options / 🔍 server |
| 20 | Non-assignee member updates task | 403 | none | Controls hidden | 🔍 |
| 21 | Assignee edits title/priority | 403 | none | Not offered | 🔍 |
| 22 | Past due date set | 400 `BAD_REQUEST` | none | `min` on date input + server message | 🔍 |
| 23 | Unchanged overdue date on update | 200 | updated | — | 🔍 |
| 24 | Stale task version | 409 `TASK_VERSION_CONFLICT` | none | "Someone else changed this task" + refetch | ✅ UI / 🔍 server |
| 25 | Unknown/non-numeric ids | 404 / 400 `INVALID_PARAMETER` | none | Not-found state | 🔍 |
| 26 | Malformed JSON / bad enum | 400 `MALFORMED_REQUEST` | none | Generic error | 🔍 |
| 27 | Comment empty / >5000 | 400 | none | Disabled submit + server message | 🔍 |
| 28 | Edit another user's comment | 403 | none | Edit not offered | 🔍 |
| 29 | Comment on inaccessible task | 404/403 | none | Not-found state | 🔍 |
| 30 | Mark another user's notification read | 404 | none | — | 🔍 |
| 31 | Expired access token | 401 → refresh → retry once | refresh token rotated | Invisible to user | ✅ client (7 tests) |
| 32 | Concurrent 401s | one refresh shared | one rotation | Invisible | ✅ client |
| 33 | Refresh fails | session cleared | — | Redirect to login | ✅ client |
| 34 | Removed from project while holding tasks | tasks keep assignee | none | Shown as "Former member" | 🔍 (owner decision pending) |
| 35 | Open redirect via `?next=` | ignored | — | Falls back to `/organizations` | ✅ (unit) |

Backend integration tests for rows marked 🔍 are the highest-priority next work (Testcontainers + MySQL).
