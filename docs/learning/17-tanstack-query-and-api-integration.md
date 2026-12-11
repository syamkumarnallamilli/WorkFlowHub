# 17 — TanStack Query and API Integration

## 1. What it means
Server state caching, invalidation and the single API client with refresh.

## 2. Why WorkFlowHub needs it
Lists, mutations and tenant switching must stay consistent.

## 3. Real feature where it is used
Task list with status/assign mutations; refresh single-flight.

## 4. Source files
- `src/lib/api/Client.ts`
- `src/features/tasks/components/TaskList.tsx`

## 5. Code from the project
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

```tsx
// frontend/src/features/tasks/components/TaskList.tsx
  const changeStatus = useMutation({
    mutationFn: ({ task, status }: { task: TaskDto; status: TaskStatus }) =>
      taskApi.changeStatus(task, status),
    onMutate: () => setActionError(null),
    onError: (error) => {
      setActionError(
        error instanceof ApiError && error.code === "TASK_VERSION_CONFLICT"
          ? "Someone else changed this task. The list was refreshed — try again."
          : getErrorMessage(error),
      );
    },
    onSettled: () =>
      queryClient.invalidateQueries({ queryKey: ["tasks", projectId] }),
  });
```

## 6. How the code works internally
Concurrent 401s share one in-flight refresh promise, so only one rotation happens. Mutations invalidate the `["tasks", projectId]` key; switching organization clears the cache so another tenant's data cannot show.

## 7. Common mistakes
- Fetching in `useEffect`.
- Not invalidating after mutations.
- Keeping data of the previous tenant after switching.

## 8. Interview questions
1. Why single-flight refresh?

## 9. Strong model answers
1. Refresh tokens rotate; two parallel refreshes would make the second fail and log the user out.

## 10. Practical exercise
Add optimistic update for status changes with rollback on error.
