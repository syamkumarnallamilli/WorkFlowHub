# 01 — Product Overview
WorkFlowHub is an original multi-tenant work-execution and team-coordination SaaS. It connects **organizations → people → teams → projects → tasks** so teams can see ownership, blockers and progress.

It is not a Git host, a Jira clone or a Teams clone. GitHub (ownership, discussion, traceability), Jira (work-item lifecycle, filters) and Microsoft Teams (team context, notifications) were studied only for the problems they solve; branding, layouts, navigation and terminology are WorkFlowHub's own.

## Fixed domain boundaries
| Concept | Meaning |
|---|---|
| `User` | Global account identity |
| Platform Admin | Global platform role (`User.platformRole`); never an organization role |
| `OrganizationMember` | A user's membership, status and role (`ORG_ADMIN`, `MANAGER`, `MEMBER`) inside **one** organization |
| `EmployeeProfile` | Professional profile attached to an `OrganizationMember` (not global) |
| `TeamMember` | An active organization member's membership in a team |
| `ProjectTeam` | A team participating in a project |
| `ProjectMember` | An individual explicitly added to a project |
| Task assignee | One accountable individual; must be an active organization member **and** an explicit `ProjectMember` |

Adding a team to a project never adds its people. Organization invitations and project membership are separate; project membership never grants organization membership.

## Who uses it
Organization Admin, Manager, Member (a user can hold a different role in each organization).

**Verification legend:** ✅ verified by executed check · 🔍 reviewed in source only (backend could not be compiled or run in the build environment) · ⬜ not tested.
