# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Expense tracker monorepo (early stage: auth + categories on the backend, login/register on the frontend). Project docs and code comments are in Russian.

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

**Auth.** Stateless JWT (HS256, access token only, no refresh) via Spring Security `oauth2-resource-server`: `auth.JwtConfig` defines `JwtEncoder`/`JwtDecoder`/BCrypt beans, `config.SecurityConfig` makes `/api/auth/**`, health and Swagger public and everything else `authenticated()`. Secret comes from `JWT_SECRET` (`app.jwt.secret`, validated ≥ 32 chars — app fails to start without it; `dev` profile has a default). Endpoints: `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/users/me`. In controllers get the caller via `@AuthenticationPrincipal Jwt jwt` → `jwt.getSubject()` is the user id. Errors are `ProblemDetail` from `config.GlobalExceptionHandler`.

**Frontend auth (session).** Login/register are server actions (`features/auth/{login,register}/api`) that call the backend, store `accessToken` in the httpOnly cookie `session` (`entities/session`: `setSession`/`getSessionToken`/`clearSession`, `server-only`; cookie expires with the token) and `redirect()` to the safe `?from=` path. `src/proxy.ts` only does an optimistic check: no cookie on a non-public page → `/login?from=<path>` (public pages are `publicRoutes` in `shared/config`). Real validation is the backend: an RSC that gets 401 (`getCurrentUser` returns `null`) redirects to `/login`. Logout = delete cookie (`features/auth/logout`). Forms: react-hook-form + zod (`zodResolver`, schemas mirror backend Bean Validation in `model/schema.ts`), submitted via `startTransition(() => action(values))`; server actions re-validate with the same schema and return `FormActionResult` (`fieldErrors` + `formError`, `shared/lib/form.ts`), applied with `applyFormResult(form, result)`. Field UI: `InputField` (`shared/ui/input-field.tsx`) on top of shadcn `Field`.

**Frontend architecture: Feature-Sliced Design.** `frontend/src` follows FSD (https://feature-sliced.design). Layers, top to bottom — a module may import only from layers **below** it:
- `app/` — Next.js App Router (routing, layouts, `globals.css`) and the FSD *app* layer. Route files are thin: `export { LoginPage as default } from "@/views/login"` + `metadata`. Route groups like `(auth)` hold shared layouts.
- `views/` — FSD *pages* layer (renamed so it doesn't clash with Next's Pages Router `pages/`). One slice per screen: `views/<page>/ui/<page>-page.tsx`.
- `widgets/` — large composite UI blocks reused across pages (create when needed).
- `features/` — user actions with business value: `features/auth/login`, `features/auth/register`, `features/auth/logout` (`auth/` is just a group folder — no shared code in it).
- `entities/` — business entities: `entities/session`, `entities/user` (types from the OpenAPI schema, server-side fetchers).
- `shared/` — no business logic: `shared/api` (client, generated schema, ProblemDetail), `shared/ui` (shadcn components), `shared/lib` (`cn`, form helpers, `safeRedirectPath`), `shared/config` (`routes`, `publicRoutes`).

Rules: slices inside one layer don't import each other (compose them in a higher layer, e.g. `views/home` gets the token from `entities/session` and passes it to `entities/user`). Every slice exposes a public API via `index.ts`; import slices only through it (`@/features/auth/login`, not `.../ui/login-form`). `shared` has no `index.ts` per layer: import by segment (`@/shared/api`, `@/shared/config`) and shadcn components by file (`@/shared/ui/button`). Segments inside a slice: `ui/` (components), `model/` (schemas, types, state), `api/` (server actions, requests), `lib/`, `config/`. Files that touch cookies or the server-side token start with `import "server-only"`; server actions start with `"use server"`.

**Modules talk via CQRS.** A feature module never calls another module's service/repository directly. It sends a `Command<R>` through `CommandBus.send(...)` or a `Query<R>` through `QueryBus.ask(...)` (`com.expensetracker.common.cqrs`). Each module exposes its contract in `<feature>.api` (commands, queries, view records, exceptions); everything else in the module is package-private. Handlers are Spring beans implementing `CommandHandler<C, R>` / `QueryHandler<Q, R>` and are auto-registered by message type (duplicates fail at startup). Example: `auth` hashes the password and sends `user.api.RegisterUserCommand`; it reads credentials via `FindUserCredentialsByEmailQuery`. Second example: `category` — `CategoryController` depends only on the buses, handlers are thin adapters over package-private `CategoryService`, and every `category.api` message carries `userId` so ownership is enforced inside the module (foreign category → `CategoryNotFoundException`, i.e. 404). Handlers/services may themselves call the buses (`CategoryService.create` asks `GetUserByIdQuery`): buses collect handlers via `ObjectProvider` and build the registry in `afterSingletonsInstantiated()`, so this does not create a bean cycle.

**Validation.** Request DTOs use Bean Validation annotations + `@Valid @RequestBody`; constraints on `@PathVariable` (e.g. ObjectId `@Pattern` in `CategoryController`) use Spring MVC's built-in method validation — don't add `@Validated` on controllers. Both paths return 400 `ProblemDetail` with an `errors: {field: message}` map from `GlobalExceptionHandler`.

**Docker images.** Both Dockerfiles are multi-stage with a `dev` target (used by `compose.dev.yaml`) and a production target (`runtime` for backend, `runner` for frontend — Next.js `output: "standalone"`).

## Conventions

- Backend packages are organized by feature: `com.expensetracker.<feature>` with controller/service/repository/model side by side. Cross-cutting config goes in `com.expensetracker.config`.
- Backend integration tests extend `AbstractIntegrationTest` (singleton `MongoDBContainer("mongo:8")` with `@ServiceConnection`, test JWT secret). Test class names must end in `Tests`/`Test` for Surefire to pick them up.
- Add shadcn components via `npx shadcn@latest add <component>` (`components.json` aliases point to `frontend/src/shared/ui`); `cn()` is in `frontend/src/shared/lib/utils.ts`. Check the generated import of `cn` — the CLI once emitted `from "cn"` and installed an unrelated npm package `cn`; it must be `@/shared/lib/utils`.
- Frontend UI text and comments are in Russian; new screens follow FSD (see Architecture) — route file in `app/`, screen in `views/`, actions in `features/`, domain models in `entities/`.
