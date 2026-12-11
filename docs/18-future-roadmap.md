# 18 — Future Roadmap
1. Compile and run the backend; fix whatever the first build reports.
2. Testcontainers integration tests: tenant-isolation matrix, assignment eligibility, invitation lifecycle, refresh rotation, password reset.
3. Flyway baseline (verify the Boot 4 starter) and `ddl-auto=validate`.
4. Pagination for projects, teams, members, invitations; search and filters.
5. Real email provider; rate limiting (Redis, justified by auth endpoints).
6. MongoDB activity log (needs a defined audit requirement); mentions; realtime (WebSocket) only after measured need.
7. Project edit UI; task field editing; auto-unassign policy on removal.
8. Dependencies, milestones, capacity/workload intelligence — each needs a user problem and explicit rules first.
