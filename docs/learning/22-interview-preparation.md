# 22 — Interview Preparation

## 1. What it means
Questions you should answer from this project.

## 2. Why WorkFlowHub needs it
Portfolio projects are discussed in depth.

## 3. Real feature where it is used
All modules.

## 4. Source files
- `docs/**`

## 5. Code from the project
```text
Be ready to say which parts are verified (frontend build/tests, state machine) and which are not (backend compile/run).
```

## 6. How the code works internally
Prepare a two-minute architecture story, then drill into auth, tenancy and the project-team vs project-member decision.

## 7. Common mistakes
- Claiming features work without evidence.
- Reciting technologies without trade-offs.

## 8. Interview questions
1. Explain team vs project member.
2. How do you prevent cross-tenant access?
3. How do you handle concurrent edits?
4. How would you prove the backend works?

## 9. Strong model answers
1. A team is a group of people; a project member is an explicit individual on a project. Adding a team does not add people because ownership and access must stay deliberate.
2. Derive the organization from the token, verify active membership in the database each request, filter every query by organization, return 404 for foreign resources, and test it.
3. Optimistic locking with a version sent by the client; 409 on mismatch and a refetch in the UI.
4. Compile and run it, then Testcontainers integration tests for authorization and tenancy.

## 10. Practical exercise
Record yourself giving the architecture story in under two minutes.
