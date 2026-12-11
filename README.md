# WorkFlowHub

Multi-tenant work-execution and team-coordination SaaS: organizations → people → teams → projects → tasks, with comments and notifications.

**Read first:** `docs/00-existing-project-audit.md` and `docs/17-implementation-status.md` say exactly what is verified and what is not. In particular, the backend changes were **not compiled or run** in the environment that produced them.

## Stack
Backend: Java 25, Spring Boot 4.1.1, Spring Security (JWT + HttpOnly refresh cookie), JPA/Hibernate, MySQL.
Frontend: Next.js App Router, React, TypeScript, Tailwind CSS 4, TanStack Query.

## Run locally
1. **MySQL:** create database `workflowhub`.
2. **Backend:** `cd backend && cp .env.example .env`, set `DB_PASSWORD` and `JWT_SECRET` (both required), then `./mvnw spring-boot:run` (JDK 25). API: http://localhost:8080. In development, OTP and password-reset codes are printed to the backend console (`ConsoleEmailService`).
3. **Frontend:** merge `frontend/src` into your Next.js project (your `package.json` was not supplied), copy `frontend/.env.example` to `.env.local`, then `npm install && npm run dev`. App: http://localhost:3000.
4. **Docker:** `cp .env.example .env`, edit secrets, `docker compose up --build`. (Written, not executed.)

## Tests
- Frontend: `npx tsc --noEmit && npx vitest run && npm run build`. Dev dependencies: `vitest jsdom @testing-library/react @testing-library/user-event @testing-library/jest-dom @testing-library/dom @vitejs/plugin-react@4 axe-core` (use `--legacy-peer-deps` if npm reports a peer conflict). `frontend/vitest.config.ts` and `src/test/setup.ts` are included.
- Responsive check (real browser): copy `frontend/e2e/viewport.html` to `public/`, build and start the app on :3000, run `node frontend/e2e/mock-api.mjs`, then `python frontend/e2e/responsive.py` (needs Firefox, geckodriver, `pip install selenium`). `mock-api.mjs` is a throwaway test fixture, not part of the product.
- Backend: `./mvnw verify` (needs MySQL, `DB_PASSWORD`, `JWT_SECRET`). Only `contextLoads` and `TaskStatusTransitionsTest` exist.

## Documentation
`docs/` — 00–18 technical set (architecture, database, generated API reference and authorization matrix, edge-case matrix, deployment), `docs/diagrams/diagrams.md` (20 Mermaid diagrams), `docs/learning/` (25 guides built from real code, including DSA), and the master `.docx` with the new sections 42–50 appended.

## Security notes
Never commit `.env`. Rotate any secret that was ever in an archive. Set `COOKIE_SECURE=true` over HTTPS. Remove `/api/test-api` and replace the console email stub before production. Cross-site hosting needs a `SameSite=None; Secure` refresh cookie.
