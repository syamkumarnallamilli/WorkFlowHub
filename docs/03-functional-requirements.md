# 03 — Functional Requirements and Status
Legend — Backend / Frontend: ✔ implemented · ◐ partial · ✘ not built. See 17 for evidence.

| Area | Capability | Backend | Frontend |
|---|---|---|---|
| Auth | Register, verify email (OTP), login, refresh (rotating), logout | ✔ | ✔ |
| Auth | Forgot / reset password (OTP, revokes sessions) | ✔ new | ✔ |
| Organization | Create with primary location, select/switch, update name | ✔ | ✔ |
| Members | List, change role, remove, last-admin protection | ✔ | ✔ |
| Invitations | Send, revoke, preview, accept, reject | ✔ | ✔ |
| Employee profile | View, edit own, admin edit | ✔ | ✔ |
| Teams | CRUD-lite, activate/deactivate, members | ✔ | ✔ |
| Projects | Create, list, view, update, status | ✔ | ◐ (create/list/view; update UI not built) |
| Project members / teams | Add, remove, list | ✔ | ✔ |
| Tasks | Create, list (paginated), view, update, assign, status rules, optimistic locking | ✔ | ✔ (no edit-fields form; status + assign + create) |
| My work | Tasks assigned to me | ✔ new | ✔ |
| Comments | Add, edit own, delete own / moderate | ✔ new | ✔ |
| Notifications | List, unread count, mark read / all | ✔ new | ✔ |
| Activity history (MongoDB) | — | ✘ | ✘ |
| Mentions, attachments, search, analytics, billing | — | ✘ | ✘ |
