# 13 — Error Handling
```mermaid
flowchart TD
  R[Request] --> S{Security filter}
  S -- no/invalid token --> E401[401 entry point]
  S -- ok --> C[Controller @Valid]
  C -- validation --> V[400 fieldErrors map]
  C --> SV[Service]
  SV -- BusinessException --> M[Status by code: 400/401/403/404/409]
  SV -- AccessDenied --> E403[403]
  SV -- ResourceNotFound --> E404[404]
  SV -- DB unique violation --> E409[409 DATA_INTEGRITY_VIOLATION]
  SV -- unexpected --> E500[500, generic message]
```
Frontend: `ApiError` carries `status`, `code`, `fieldErrors`; forms map `fieldErrors` to fields; `getErrorMessage` yields a safe message; list pages show `ErrorState` with retry.
