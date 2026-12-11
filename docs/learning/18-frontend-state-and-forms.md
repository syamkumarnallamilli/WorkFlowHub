# 18 — Frontend State and Forms

## 1. What it means
External stores, controlled forms and accessible validation.

## 2. Why WorkFlowHub needs it
The access token must live outside React state and storage.

## 3. Real feature where it is used
Session store; create-task dialog.

## 4. Source files
- `src/lib/auth/session.ts`
- `src/features/auth/useSession.ts`
- `src/components/forms/TextField.tsx`

## 5. Code from the project
```ts
// frontend/src/features/auth/useSession.ts
export function useSession(): SessionState {
  return useSyncExternalStore(
    session.subscribe,
    session.getState,
    session.getServerState,
  );
}
```

```tsx
// frontend/src/components/forms/TextField.tsx
        aria-describedby={describedBy}
        className={`h-11 w-full rounded-xl border bg-[var(--surface-elevated)] px-3 text-sm text-[var(--foreground)] outline-none transition placeholder:text-[var(--muted-foreground)] focus:border-[var(--primary)] focus:ring-2 focus:ring-[var(--primary)]/30 ${
          error ? "border-[var(--danger)]" : "border-[var(--border)]"
```

## 6. How the code works internally
`useSyncExternalStore` subscribes React to the in-memory session. Fields wire `aria-invalid` and `aria-describedby` to their error text so screen readers announce problems.

## 7. Common mistakes
- Storing tokens in localStorage.
- Errors shown only by colour.
- Allowing double submission.

## 8. Interview questions
1. Why not Redux?

## 9. Strong model answers
1. The session is tiny and server data lives in TanStack Query; an external store with `useSyncExternalStore` is enough.

## 10. Practical exercise
Add an "unsaved changes" warning to the profile form.
