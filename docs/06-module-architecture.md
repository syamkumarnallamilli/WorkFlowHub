# 06 — Module Architecture
```mermaid
flowchart TB
  auth --> user
  auth --> verification
  auth --> organisation
  organisation --> user
  employee --> organisation
  team --> organisation
  project --> organisation
  project --> team
  task --> project
  task --> notification
  project --> notification
  comments[task.CommentService] --> task
  comments --> notification
  common[(common: exceptions, responses, email)]
  config[(config: security, CORS, CSRF)]
```
Rules: controllers hold no business logic; authorization lives in services via `OrganizationAuthorizationService`; the task status state machine is a pure class (`task/domain/TaskStatusTransitions`) so it is testable without Spring; comments reuse `TaskService.getTask` as their access gate so comment and task visibility cannot drift.
