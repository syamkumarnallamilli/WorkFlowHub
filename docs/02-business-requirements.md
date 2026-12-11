# 02 — Business Requirements
1. Organizations manage their own people; one user may belong to many organizations with different roles.
2. Work is organized as projects containing tasks; people are grouped into teams.
3. Managers see who owns what and what is blocked; members see only the projects they belong to.
4. Collaboration (discussion, notifications) must never leak across organizations or projects.
5. Every action that changes data must be attributable to a user.

## Decisions taken (owner may change)
| Decision | Chosen default |
|---|---|
| Task status model | TODO→IN_PROGRESS/CANCELLED; IN_PROGRESS→TODO/IN_REVIEW/DONE/CANCELLED; IN_REVIEW→IN_PROGRESS/DONE/CANCELLED; DONE→IN_PROGRESS; CANCELLED→TODO |
| Who changes status | Assignee: status only. Cancel/reopen: manager or org admin |
| Past due dates | Rejected when being set or changed; today allowed |
| Removing a member who owns tasks | Tasks keep the assignee (flagged for owner decision) |
| Mentions | Deferred (no user problem agreed yet) |

## Rejected alternatives
Microservices, Kafka and Kubernetes (no measured need); auto-adding team members to a project (breaks explicit ownership); Skill entity (skills are an embedded collection); `Project.updatedBy` (history belongs in an audit design).
