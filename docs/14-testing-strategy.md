# 14 — Testing Strategy and Evidence
| Layer | Tooling | State |
|---|---|---|
| Frontend unit/component | Vitest + Testing Library (jsdom) | ✅ 29 tests: API client (refresh, CSRF, errors), task helpers, redirect guard, TextField, TaskList permissions/conflict/empty, Dialog keyboard behaviour, axe checks |
| Frontend accessibility | axe-core in jsdom | ✅ core components; contrast not checked (no layout engine) |
| Frontend responsive | Real headless Firefox, `frontend/e2e/responsive.py` + throwaway mock API | ✅ 20 screens × 7 widths = 140 checks, 0 overflow |
| Backend pure logic | `TaskStatusTransitions` compiled and executed with javac | ✅ all assertions; JUnit version in `src/test` (not executed) |
| Backend unit/integration | JUnit 5, Mockito, Testcontainers (MySQL) | ⬜ only `contextLoads` exists |
| End-to-end (real backend) | — | ⬜ |
| Security (tenant isolation matrix) | — | ⬜ highest priority |
| Load/performance | — | ⬜ |

## Run
Frontend: `npx tsc --noEmit && npx vitest run && npm run build`. Responsive: start the app on :3000, `node e2e/mock-api.mjs`, `python e2e/responsive.py` (needs Firefox + geckodriver + selenium).
Backend: `./mvnw verify` (needs MySQL and `DB_PASSWORD`, `JWT_SECRET`).
