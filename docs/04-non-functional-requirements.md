# 04 — Non-functional Requirements
| Concern | Requirement | Current state |
|---|---|---|
| Security | Server-side authorization on every route; tenant isolation; no secrets in source | Secrets externalized; authorization in services 🔍; no integration tests ⬜ |
| Availability of data | MySQL is the source of truth | ✔ |
| Pagination | Bounded page size (≤100) on potentially large lists | Tasks, comments, notifications, my-tasks ✔ 🔍; projects/teams/members/invitations lists still unbounded |
| Accessibility | Semantic HTML, keyboard, labelled controls, focus management | Dialog focus trap + axe tests on core components ✔ (jsdom, no contrast) |
| Responsive | 320–1440 | 20 screens × 7 widths in real Firefox: 0 overflow ✔ |
| Performance | No N+1, indexes by query pattern | Not measured ⬜ |
| Observability | Structured logging | Basic only |
| Reproducibility | Documented env, Docker, CI | Files provided; Docker/CI not executed ⬜ |
