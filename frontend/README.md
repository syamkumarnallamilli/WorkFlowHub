# WorkFlowHub — Premium SaaS Frontend Prototype

Production-style Next.js + TypeScript + TanStack Query + Tailwind + Lucide frontend aligned to the supplied WorkFlowHub specification and the uploaded Spring Boot backend.

## Run

```bash
npm install
cp .env.example .env.local
npm run dev
```

Default mode is `mock`, so every screen works without a running backend. Set `NEXT_PUBLIC_API_MODE=real` to use the API client against the Spring Boot backend.

## Architecture

- `src/app` — route-level pages and layouts; every major route is isolated in its own file.
- `src/components` — reusable UI and application shell.
- `src/features` — domain components grouped by business capability.
- `src/lib/api` — typed API client, endpoint services, query keys and mock adapters.
- `src/lib/mock` — realistic prototype data and local mutation behavior.
- `src/hooks` — reusable query/mutation hooks.
- `src/types` — domain contracts mirroring backend DTOs/enums.

## Backend coverage

The client maps to the uploaded controllers for auth, organizations, members, invitations, projects, project members/teams, tasks, teams/team members, employee profiles and CSRF. Activity, notification feeds and task comments are intentionally mocked because the supplied backend currently exposes entities/repositories for some of these concepts but no corresponding REST controller in the uploaded source.

## UX principles

The prototype includes responsive mobile layouts, loading/empty/error states, optimistic-feeling interactions, confirmation dialogs, toast feedback, role-aware controls, organization switching, command-style navigation, pagination/filter/search patterns and realtime-style activity indicators.
