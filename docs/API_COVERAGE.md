# API Coverage Matrix

| Domain | Real client | Mock prototype |
|---|---|---|
| Auth register/verify/resend/login/select/refresh/logout/me | Yes | Yes |
| Organizations CRUD/list | Yes | Yes |
| Organization members/role/remove | Yes | Yes |
| Organization invitations | Yes | Yes |
| Project CRUD/overview | Yes | Yes |
| Project members | Yes | Yes |
| Project teams | Yes | Yes |
| Tasks CRUD/assignment | Yes | Yes |
| Teams CRUD/activation | Yes | Yes |
| Team members | Yes | Yes |
| Employee profiles | Yes | Yes |
| CSRF endpoint | Real endpoint available | Not required in prototype |
| Activity timeline | Planned/mock | Yes |
| Notifications feed | Entity/repository exists; controller not present in supplied backend | Yes |
| Task comments | Entity/repository exists; controller not present in supplied backend | Yes |

The mock layer is deliberately kept behind the same feature-facing hook patterns so UI work can continue before every backend endpoint is available.
