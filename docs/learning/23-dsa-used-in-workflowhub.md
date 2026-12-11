# 23 — DSA Used in WorkFlowHub
Only structures that appear in the code are listed, each with its real file. Complexities are for the code as written.

## 1. Enum-keyed adjacency table (`EnumMap` + `EnumSet`)
**Status:** Implemented
- **File:** `task/domain/TaskStatusTransitions.java`
- **Exact use case:** Is a status move legal? The state machine is a directed graph stored as an adjacency map.
```java
// task/domain/TaskStatusTransitions.java
    public static boolean isAllowed(TaskStatus from, TaskStatus to) {
        return from == to || ALLOWED.get(from).contains(to);
    }
```
- **Why this structure:** Keys are a tiny fixed enum; `EnumMap`/`EnumSet` are array/bit-set backed with no hashing.
- **Time complexity:** O(1) per check (EnumSet membership).
- **Space complexity:** O(S + E) for S statuses and E allowed edges (here 5 and 12).
- **Alternatives:** `switch` statement; `Map<Status, List<Status>>` (slower, no benefit).
- **Interview questions:** Why not store transitions in the database? How would you detect an unreachable state in this graph?

## 2. Insertion-ordered de-duplication (`LinkedHashMap`)
**Status:** Implemented
- **File:** `task/service/CommentServiceImpl.java`
- **Exact use case:** Notify the assignee and the creator once each, never the author.
```java
// task/service/CommentServiceImpl.java
        Map<Long, User> recipients = new LinkedHashMap<>();

        if (task.getAssignedToUser() != null) {
            recipients.put(
                    task.getAssignedToUser().getId(),
                    task.getAssignedToUser()
            );
        }
        if (task.getCreatedBy() != null) {
            recipients.putIfAbsent(
                    task.getCreatedBy().getId(),
                    task.getCreatedBy()
            );
        }
        recipients.remove(author.getId());
```
- **Why this structure:** Key by user id gives O(1) duplicate detection and stable iteration order.
- **Time complexity:** O(k) for k candidate recipients (k ≤ 2 today).
- **Space complexity:** O(k).
- **Alternatives:** `Set<Long>` plus a list; stream `distinct()` with a custom key.
- **Interview questions:** Why `putIfAbsent`? What if you add watchers (k grows)?

## 3. Case-insensitive ordered set (`TreeSet` with `CASE_INSENSITIVE_ORDER`)
**Status:** Implemented
- **File:** `employee/service/EmployeeProfileServiceImpl.java`
- **Exact use case:** Skills are trimmed, whitespace-collapsed and de-duplicated ignoring case; the first spelling wins; results come out case-insensitively sorted.
```java
// employee/service/EmployeeProfileServiceImpl.java
    private Set<String> normalizeSkills(Set<String> skills) {
        return skills.stream()
                .filter(skill -> skill != null && !skill.isBlank())
                .map(String::trim)
                .map(skill -> skill.replaceAll("\\s+", " "))
                .collect(Collectors.toCollection(() ->
                        new TreeSetIgnoringCase()
                ));
    }
```
- **Why this structure:** A comparator-based tree set defines "equal" as "equal ignoring case", which a `HashSet` cannot.
- **Time complexity:** O(n log n · L) for n skills of length L.
- **Space complexity:** O(n).
- **Alternatives:** Lower-case keys in a `HashMap<String,String>` (O(n) average) preserving first spelling and input order.
- **Interview questions:** Why does a `TreeSet` change the output order compared to a `LinkedHashSet`?

## 4. Hash-set filtering instead of nested loops
**Status:** Implemented
- **File:** `frontend/src/features/projects/components/ProjectPeoplePanel.tsx`
- **Exact use case:** Offer only organization members who are not yet project members.
```tsx
// frontend/src/features/projects/components/ProjectPeoplePanel.tsx
  const memberIds = new Set(members.map((m) => m.userId));
  const memberCandidates = (orgMembers.data ?? []).filter(
    (m) => m.status === "ACTIVE" && !memberIds.has(m.userId),
  );
  const teamIds = new Set((projectTeams.data ?? []).map((t) => t.teamId));
```
- **Why this structure:** Building a Set of existing ids makes each membership check O(1).
- **Time complexity:** O(m + n) for m members and n candidates (naive nested search: O(m·n)).
- **Space complexity:** O(m).
- **Alternatives:** Server-side "eligible members" endpoint (better for very large organizations).
- **Interview questions:** When does client-side filtering stop being acceptable?

## 5. Comparator sort on a copied array
**Status:** Implemented
- **File:** `frontend/src/components/data-display/DataTable.tsx`
- **Exact use case:** Click-to-sort columns; null values sort last.
```tsx
// frontend/src/components/data-display/DataTable.tsx
    return [...data].sort(
      (a, b) => {
        const first = getValue(a);
        const second = getValue(b);

        if (
          first === undefined ||
          first === null
        ) {
          return 1;
        }
```
- **Why this structure:** The array is copied first so React state/props are never mutated; `Array.prototype.sort` is stable.
- **Time complexity:** O(n log n).
- **Space complexity:** O(n) for the copy.
- **Alternatives:** Server-side sorting with pagination.
- **Interview questions:** Why copy before sorting? What does stability guarantee for equal keys?

## 6. Offset pagination with a tie-breaker
**Status:** Implemented (unverified at runtime)
- **File:** `task/service/TaskServiceImpl.java`
- **Exact use case:** Bounded pages of tasks, comments and notifications; size is clamped to 1..100, ordering ends with `id` so pages never overlap.
```java
// task/service/TaskServiceImpl.java
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(
                        safePage,
                        safeSize,
                        org.springframework.data.domain.Sort.by(
                                org.springframework.data.domain.Sort.Direction.DESC,
                                "id"
                        )
                );

        return com.workflowhub.backend.common.response.PagedResponse.from(
                taskRepository
                        .findAllByProjectIdAndOrganizationId(
```
- **Why this structure:** Bounds memory and response size; deterministic order avoids duplicates/skips between pages.
- **Time complexity:** Database cost O(offset + size) per page; app work O(size).
- **Space complexity:** O(size).
- **Alternatives:** Keyset (seek) pagination for very deep pages.
- **Interview questions:** What is wrong with OFFSET at page 100 000? How does keyset pagination fix it?

## 7. Memoizing an in-flight promise (single-flight)
**Status:** Implemented
- **File:** `frontend/src/lib/api/Client.ts`
- **Exact use case:** Many parallel requests that get 401 share one refresh call, because refresh tokens rotate.
```ts
// frontend/src/lib/api/Client.ts
export function refreshSession(): Promise<boolean> {
  if (!refreshInFlight) {
    refreshInFlight = performRefresh().finally(() => {
      refreshInFlight = null;
    });
  }
  return refreshInFlight;
}
```
- **Why this structure:** Caching the pending promise collapses N concurrent callers into one operation.
- **Time complexity:** O(1) per caller after the first.
- **Space complexity:** O(1).
- **Alternatives:** A mutex/queue.
- **Interview questions:** What breaks if two refreshes run at once with rotating tokens?

## 8. Observer pattern with a `Set` of listeners
**Status:** Implemented
- **File:** `frontend/src/lib/auth/session.ts`
- **Exact use case:** React components subscribe to the in-memory session via `useSyncExternalStore`.
```ts
// frontend/src/lib/auth/session.ts
const listeners = new Set<() => void>();

function emit() {
  listeners.forEach((listener) => listener());
}

function readStoredOrganizationId(): number | null {
  if (typeof window === "undefined") return null;
```
- **Why this structure:** A `Set` prevents double subscription and gives O(1) unsubscribe.
- **Time complexity:** Subscribe/unsubscribe O(1); notify O(L) for L listeners.
- **Space complexity:** O(L).
- **Alternatives:** Context + reducer.
- **Interview questions:** Why must `getSnapshot` return a stable reference?

## 9. String normalization
**Status:** Implemented
- **File:** `backend `PasswordResetService.normalize`, frontend `toSlug``
- **Exact use case:** Emails are trimmed and lower-cased (`Locale.ROOT`); organization slugs are generated by regex.
```tsx
// frontend/src/app/(public)/auth/create-organization/page.tsx
function toSlug(value: string) {
  return value
    .toLowerCase()
    .trim()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-+|-+$/g, "")
    .slice(0, 100);
}
```
- **Why this structure:** Canonical forms make uniqueness checks reliable.
- **Time complexity:** O(L) per string.
- **Space complexity:** O(L).
- **Alternatives:** Unicode normalization (NFKC) for international names.
- **Interview questions:** Why `Locale.ROOT` and not the default locale?

## Not implemented — do not claim these
| Topic | Status | Where it would apply |
|---|---|---|
| Graphs / topological sort | Not implemented | Task dependencies (future feature) |
| Queues / background processing | Not implemented | Async email, outbox for activity log |
| PriorityQueue / heaps | Not implemented | Priority scheduling, workload balancing |
| Binary search, trees, DP, greedy | Not implemented | No current feature needs them |
| Hashing (SHA-256 for OTP/refresh tokens, BCrypt for passwords) | Library use, not a data structure written here | Credential storage |
