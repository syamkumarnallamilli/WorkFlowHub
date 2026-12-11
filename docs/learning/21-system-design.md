# 21 — System Design

## 1. What it means
Trade-offs behind the architecture.

## 2. Why WorkFlowHub needs it
Interviewers ask why decisions were made.

## 3. Real feature where it is used
Modular monolith, MySQL as source of truth, deferring Redis/Mongo/WebSocket.

## 4. Source files
- `docs/05-system-architecture.md`
- `docs/18-future-roadmap.md`

## 5. Code from the project
```text
Scale path: stateless API behind a load balancer → read replicas → cache hot reads (Redis) → async activity log (outbox → MongoDB) → WebSocket gateway.
```

## 6. How the code works internally
The API is stateless (JWT), so horizontal scaling is straightforward. The first bottlenecks would be unpaginated lists and per-request membership lookups.

## 7. Common mistakes
- Adding technologies without a measured need.
- Ignoring tenancy in caching keys.

## 8. Interview questions
1. How would you scale reads?
2. When would you add WebSocket?

## 9. Strong model answers
1. Index and paginate, add read replicas, then cache with tenant-scoped keys.
2. When polling cost or latency for notifications is a measured problem.

## 10. Practical exercise
Estimate requests per second for 10 000 users polling unread-count every minute.
