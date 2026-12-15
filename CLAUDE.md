# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Expense tracker monorepo (early stage: auth, categories and transactions on the backend; on the frontend: login/register, the app shell with sidebar, the home dashboard with a monthly summary, transactions and categories screens). Project docs and code comments are in Russian.

- `frontend/` — Next.js 16 (App Router), React 19, TypeScript, Tailwind CSS 4, shadcn/ui, npm, Node ≥ 22
- `backend/` — Spring Boot 4.2, Java 21, Maven (wrapper `./mvnw`), Spring Data MongoDB, springdoc-openapi
- MongoDB 8

## Commands

Docker (requires `cp .env.example .env` first; compose fails if Mongo credentials are unset):

```bash
docker compose up --build                                               # prod-like
docker compose -f compose.yaml -f compose.dev.yaml up --build --watch  # dev: frontend HMR, backend restarts on src/ changes, mongo-express on :8081
```

Local without Docker (Mongo still from compose):

```bash
docker compose up -d mongo
cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev \
  -Dspring-boot.run.arguments=--spring.mongodb.uri="mongodb://root:change-me@localhost:27017/expense_tracker?authSource=admin"
cd frontend && npm install && npm run dev
```

Backend:

```bash
cd backend && ./mvnw test                                        # all tests (Docker must be running — Testcontainers)
cd backend && ./mvnw test -Dtest=ExpenseTrackerApplicationTests   # single class; append #method for one test
```

Frontend (`cd frontend`): `npm run lint`, `npm run typecheck`, `npm run build`. No frontend test runner is set up.

URLs: frontend :3000, backend health `/actuator/health`, Swagger UI `/swagger-ui.html`, OpenAPI spec `/v3/api-docs` (backend on :8080).

## Architecture

**API contract flows backend → frontend.** The backend is the source of truth: springdoc generates the OpenAPI spec from controllers, and `npm run gen:api` (backend must be running; honors `API_URL`) regenerates `frontend/src/shared/api/schema.d.ts`. Never hand-edit `schema.d.ts`. After changing backend endpoints/DTOs, regenerate types before touching frontend code that uses them.

**Request routing.** All backend REST endpoints must live under `/api/...`. The frontend uses the typed `openapi-fetch` client `api` from `@/shared/api` (`frontend/src/shared/api/client.ts`):
- In the browser, `baseUrl` is empty → requests go to same-origin `/api/*`, which `next.config.ts` rewrites to `${API_URL}/api/*`. This is why there is no CORS config — don't add one. `src/proxy.ts` (Next 16 name for middleware) adds `Authorization: Bearer <token>` from the session cookie to these requests, so browser code never touches the token.
- On the server (RSC / server actions / route handlers), the client calls `API_URL` directly (`http://backend:8080` inside compose, `http://localhost:8080` by default) and the token must be passed explicitly: `headers: bearer(await getSessionToken())`.
- Backend errors are `ProblemDetail` (not in the OpenAPI schema) — use `isProblemDetail` / `problemToFormResult` from `@/shared/api`.

**Backend config.** `application.yaml` holds defaults; the Mongo URI is overridden by `SPRING_MONGODB_URI` (note Spring Boot 4 property: `spring.mongodb.uri`, not `spring.data.mongodb.uri`). The `dev` profile (`application-dev.yaml`) enables DEBUG logging for `com.expensetracker` and Mongo queries. `auto-index-creation` is on, so `@Indexed` annotations on documents create indexes at startup.

**Auth.** Stateless JWT (HS256, access token only, no refresh) via Spring Security `oauth2-resource-server`: `auth.JwtConfig` defines `JwtEncoder`/`JwtDecoder`/BCrypt beans, `config.SecurityConfig` makes `/api/auth/**`, health and Swagger public and everything else `authenticated()`. Secret comes from `JWT_SECRET` (`app.jwt.secret`, validated ≥ 32 chars — app fails to start without it; `dev` profile has a default). Auth endpoints (module `auth`): `POST /api/auth/register`, `POST /api/auth/login`. The current user `GET /api/users/me` belongs to module `user` (`UserController`, tests in `user.UserControllerTests`), not to `auth`: `auth` only issues tokens. In controllers get the caller via `@AuthenticationPrincipal Jwt jwt` → `jwt.getSubject()` is the user id. Errors are `ProblemDetail` from `config.GlobalExceptionHandler`.

**Frontend auth (session).** Login/register are server actions (`features/auth/{login,register}/api`) that call the backend, store `accessToken` in the httpOnly cookie `session` (`entities/session`: `setSession`/`getSessionToken`/`clearSession`, `server-only`; cookie expires with the token) and `redirect()` to the safe `?from=` path. `src/proxy.ts` only does an optimistic check: no cookie on a non-public page → `/login?from=<path>` (public pages are `publicRoutes` in `shared/config`). Real validation is the backend: an RSC that gets 401 (`getCurrentUser` returns `null`) redirects to `/login`. Logout = delete cookie (`features/auth/logout`). Forms: react-hook-form + zod (`zodResolver`, schemas mirror backend Bean Validation in `model/schema.ts`), submitted via `startTransition(() => action(values))`; server actions re-validate with the same schema and return `FormActionResult` (`fieldErrors` + `formError`, `shared/lib/form.ts`), applied with `applyFormResult(form, result)`. Field UI: `InputField` (`shared/ui/input-field.tsx`) on top of shadcn `Field`.

**Frontend architecture: Feature-Sliced Design.** `frontend/src` follows FSD (https://feature-sliced.design). Layers, top to bottom — a module may import only from layers **below** it:
- `app/` — Next.js App Router (routing, layouts, `globals.css`) and the FSD *app* layer. Route files are thin: `export { LoginPage as default } from "@/views/login"` + `metadata`. Route groups hold shared layouts: `(auth)` for login/register, `(app)` for signed-in screens — its `layout.tsx` loads the user (401 → `/login`) and renders `widgets/app-shell` (sidebar nav + profile).
- `views/` — FSD *pages* layer (renamed so it doesn't clash with Next's Pages Router `pages/`). One slice per screen: `views/<page>/ui/<page>-page.tsx`.
- `widgets/` — large composite UI blocks: `widgets/app-shell` (sidebar: nav, profile, logout), `widgets/month-summary` (income/expense/balance + expenses by category), `widgets/transaction-list` (table, pagination, optional filters as a plain GET form — state lives in the URL; the home page passes its own `pageHref`). Page size is 10 (`TRANSACTIONS_PAGE_SIZE`); the home month is `?month=YYYY-MM` (`shared/lib/month.ts`).
- `features/` — user actions with business value: `features/auth/{login,register,logout}`, `features/transaction/{upsert,delete}`, `features/category/{upsert,delete}` (`auth/`, `transaction/`, `category/` are just group folders — no shared code in them). Non-redirecting server actions return `{}` on success and call `revalidatePath`.
- `entities/` — business entities: `entities/session`, `entities/user`, `entities/category`, `entities/transaction` (types from the OpenAPI schema, server-side fetchers). springdoc marks all response fields optional, so entity types wrap views in `Required<...>`. When a slice's public API must also be usable from client components, its `server-only` fetchers go in a separate `server.ts` entry (`@/entities/transaction/server`, `@/entities/category/server`). Category icons are a fixed lucide set in `entities/category/lib/icons.ts` (the backend stores the kebab-case id; unknown ids fall back to `tag`).
- `shared/` — no business logic: `shared/api` (client, generated schema, ProblemDetail), `shared/ui` (shadcn components), `shared/lib` (`cn`, form helpers, `safeRedirectPath`), `shared/config` (`routes`, `publicRoutes`).

Rules: slices inside one layer don't import each other (compose them in a higher layer, e.g. `views/home` gets the token from `entities/session` and passes it to `entities/user`). Every slice exposes a public API via `index.ts`; import slices only through it (`@/features/auth/login`, not `.../ui/login-form`). `shared` has no `index.ts` per layer: import by segment (`@/shared/api`, `@/shared/config`) and shadcn components by file (`@/shared/ui/button`). Segments inside a slice: `ui/` (components), `model/` (schemas, types, state), `api/` (server actions, requests), `lib/`, `config/`. Files that touch cookies or the server-side token start with `import "server-only"`; server actions start with `"use server"`.

**Modules talk via CQRS.** A feature module never calls another module's service/repository directly. It sends a `Command<R>` through `CommandBus.send(...)` or a `Query<R>` through `QueryBus.ask(...)` (`com.expensetracker.common.cqrs`). Each module exposes its contract in `<feature>.api` (commands, queries, view records, exceptions); everything else in the module is package-private. Handlers are Spring beans implementing `CommandHandler<C, R>` / `QueryHandler<Q, R>` and are auto-registered by message type (duplicates fail at startup). Example: `auth` hashes the password and sends `user.api.RegisterUserCommand`; it reads credentials via `FindUserCredentialsByEmailQuery`. Second example: `category` — `CategoryController` depends only on the buses, handlers are thin adapters over package-private `CategoryService`, and every `category.api` message carries `userId` so ownership is enforced inside the module (foreign category → `CategoryNotFoundException`, i.e. 404). Third example: `transaction` (income/expense, `BigDecimal` amount stored as Decimal128, `LocalDate` date) checks the category via `category.api.GetCategoryQuery`, and `CategoryService.delete` asks `transaction.api.ExistsTransactionsByCategoryQuery` → `CategoryInUseException` (409) — modules may depend on each other's `api` in both directions. Paged lists return a module record (`TransactionPage`), not Spring `Page`; dynamic filters use `MongoTemplate` + `Criteria`; totals (`GET /api/transactions/summary?from&to` → `TransactionSummary`) use a typed Mongo aggregation grouped by type + category. Handlers/services may themselves call the buses (`CategoryService.create` asks `GetUserByIdQuery`): buses collect handlers via `ObjectProvider` and build the registry in `afterSingletonsInstantiated()`, so this does not create a bean cycle.

**Validation.** Request DTOs use Bean Validation annotations + `@Valid @RequestBody`; constraints on `@PathVariable` (e.g. ObjectId `@Pattern` in `CategoryController`) use Spring MVC's built-in method validation — don't add `@Validated` on controllers. Both paths return 400 `ProblemDetail` with an `errors: {field: message}` map from `GlobalExceptionHandler`.

**Docker images.** Both Dockerfiles are multi-stage with a `dev` target (used by `compose.dev.yaml`) and a production target (`runtime` for backend, `runner` for frontend — Next.js `output: "standalone"`).

## Conventions

- Backend packages are organized by feature: `com.expensetracker.<feature>` with controller/service/repository/model side by side. Cross-cutting config goes in `com.expensetracker.config`.
- Backend integration tests extend `AbstractIntegrationTest` (singleton `MongoDBContainer("mongo:8")` with `@ServiceConnection`, test JWT secret). Test class names must end in `Tests`/`Test` for Surefire to pick them up.
- Add shadcn components via `npx shadcn@latest add <component>` (`components.json` aliases point to `frontend/src/shared/ui`); `cn()` is in `frontend/src/shared/lib/utils.ts`. Check the generated import of `cn` — the CLI once emitted `from "cn"` and installed an unrelated npm package `cn`; it must be `@/shared/lib/utils` (it happened again with `select dialog table badge` — always check, and `npm uninstall cn` if `package.json` gained it).
- Frontend UI text and comments are in Russian; new screens follow FSD (see Architecture) — route file in `app/`, screen in `views/`, actions in `features/`, domain models in `entities/`.

## Branches (GitHub flow)

- `main` is always releasable: it builds and its tests pass. Never commit or push directly to `main` — every change goes through a branch and a pull request.
- Start each feature/fix in its own short-lived branch cut from an up-to-date `main` (`git switch main && git pull && git switch -c <branch>`).
- Branch name: `<type>/<scope>-<short-description>` in English kebab-case, where `type` and `scope` are the same as in commit messages (see Commits): `feat/frontend-home-screen`, `fix/transaction-date-filter`, `docs/readme-setup`. Omit `-<scope>` for repo-wide changes.
- One branch = one feature = one PR. Push the branch early and open a PR (draft while in progress) into `main`; keep it in sync by rebasing on `main` or merging `main` into it.
- Merge to `main` only via PR after CI is green and review is done; delete the branch after merge.

## Pull requests

- Open with `gh pr create --base main` from the pushed feature branch (`git push -u origin <branch>`); use `--draft` while work is in progress.
- **Title** follows Conventional Commits exactly like a commit summary (see Commits): `<type>(<scope>): <summary>`, English, imperative, lower case, no trailing period, ≤ 72 chars. Describe the whole branch, not its last commit (`feat: add home dashboard and categories screen`). With squash merge the title becomes the commit on `main`.
- **Description** is written from `git diff main...HEAD` and `git log main..HEAD`, not from memory, in Russian (like the project docs). Sections:
  - `## Что сделано`: what changed for the user and in the API, grouped by area (backend / frontend), with new endpoints and screens named explicitly.
  - `## Как проверить`: commands that were run (`./mvnw test`, `npm run lint`, `npm run typecheck`, `npm run build`) and manual steps in the UI.
  - `## Заметки`: breaking changes, migrations, regenerated `schema.d.ts`, new env vars/cookies, known limitations. Omit if empty.
- Keep the PR focused: one feature per PR; unrelated fixes go to their own branch.
- Update the PR description when new commits change what the branch does.

## Commits

[Conventional Commits](https://www.conventionalcommits.org), message in **English** (code comments and UI stay Russian):

```
<type>(<scope>): <summary>

<body: what and why, wrapped at 72>
```

- `type`: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `build`, `ci`, `perf`, `style`. Breaking API change → `!` after the scope (`feat(category)!: ...`) and a `BREAKING CHANGE:` footer.
- `scope`: the feature module (`auth`, `user`, `category`, `transaction`, `cqrs`) or area (`frontend`, `backend`, `docker`, `deps`); omit it for repo-wide changes.
- `summary`: imperative, lower case, no trailing period, ≤ 72 chars (`feat(transaction): add income and expense tracking`).
- One logical change per commit, and each commit builds and passes tests. A feature that spans backend and frontend is one commit: backend endpoints, regenerated `schema.d.ts` and the frontend that uses it go together.
- Never commit `.env`, `.claude/settings.local.json`, build output (`target/`, `.next/`) or `node_modules/`.
