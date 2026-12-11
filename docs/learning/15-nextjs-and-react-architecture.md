# 15 — Next.js and React Architecture

## 1. What it means
App Router route groups, layouts, client components and feature folders.

## 2. Why WorkFlowHub needs it
Public, onboarding and workspace areas need different chrome and guards.

## 3. Real feature where it is used
The workspace layout only renders the shell for signed-in users with an organization.

## 4. Source files
- `src/app/(workspace)/layout.tsx`
- `src/app/layout.tsx`

## 5. Code from the project
```tsx
// frontend/src/app/(workspace)/layout.tsx
export default function WorkspaceLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const router = useRouter();
  const state = useRequireSession();

  const needsOrganization =
    state.status === "authenticated" && state.activeOrganizationId === null;

  useEffect(() => {
    if (needsOrganization) {
      router.replace("/organizations");
    }
  }, [needsOrganization, router]);

  if (state.status !== "authenticated" || needsOrganization) {
    return (
      <div
        className="flex min-h-screen items-center justify-center text-sm text-[var(--muted)]"
        role="status"
        aria-live="polite"
      >
        Loading your workspace…
      </div>
    );
  }

  return <AppShell>{children}</AppShell>;
}
```

## 6. How the code works internally
Route groups `(public)`, `(onboarding)`, `(workspace)` share URLs without affecting paths. The workspace layout redirects anonymous visitors and users who have not chosen an organization.

## 7. Common mistakes
- Putting the app shell in the root layout (it wrapped the login page originally).
- Using client hooks in server components.

## 8. Interview questions
1. Why a route group?

## 9. Strong model answers
1. It organises files and layouts without adding URL segments.

## 10. Practical exercise
Add a `(platform-admin)` group with its own layout.
