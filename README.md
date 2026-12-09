# Expense Tracker

Монорепозиторий трекера расходов.

| Каталог | Стек |
|---|---|
| `frontend/` | Next.js 16 (App Router), TypeScript, Tailwind CSS 4, shadcn/ui, npm |
| `backend/` | Spring Boot 4.2, Java 21, Maven, Spring Data MongoDB, springdoc-openapi |
| БД | MongoDB 8 |

## Быстрый старт (Docker)

```bash
cp .env.example .env
```

**Prod-like** (собранные образы):

```bash
docker compose up --build
```

**Dev** (hot reload фронта, перезапуск бекенда при изменении `src/`, mongo-express):

```bash
docker compose -f compose.yaml -f compose.dev.yaml up --build --watch
```

**Остановить всё:**

```bash
docker compose -f compose.yaml -f compose.dev.yaml down          # остановить и удалить контейнеры (данные Mongo сохраняются)
docker compose -f compose.yaml -f compose.dev.yaml down -v       # то же + удалить volumes (БД и maven-кэш будут потеряны)
docker compose -f compose.yaml -f compose.dev.yaml down -v --rmi local  # ещё и удалить собранные образы
```

`-f compose.dev.yaml` нужен, чтобы остановить и mongo-express; для prod-like запуска достаточно `docker compose down`.
Если запускали `--watch` в текущем терминале — сначала `Ctrl+C`.

| Сервис | URL |
|---|---|
| Frontend | http://localhost:3000 |
| Backend health | http://localhost:8080/actuator/health |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI spec | http://localhost:8080/v3/api-docs |
| mongo-express (dev) | http://localhost:8081 |

## Локальная разработка без Docker

```bash
docker compose up -d mongo
cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev \
  -Dspring-boot.run.arguments=--spring.mongodb.uri="mongodb://root:change-me@localhost:27017/expense_tracker?authSource=admin"
cd frontend && npm install && npm run dev
```

## API-контракт

Бекенд — источник правды: springdoc генерирует OpenAPI-спеку, фронт получает из неё типы.

```bash
cd frontend && npm run gen:api   # бекенд должен быть запущен
```

Клиент: `frontend/src/shared/api/client.ts` (`openapi-fetch`). Браузер ходит на `/api/*`,
Next.js проксирует на бекенд (rewrites), поэтому CORS не нужен. REST-эндпоинты бекенда — под `/api/...`.

## Авторизация

JWT (HS256, только access-токен, срок жизни 24 ч). Секрет подписи — переменная `JWT_SECRET` в `.env`
(≥ 32 символов; в профиле `dev` есть значение по умолчанию).

| Метод | Путь | Описание |
|---|---|---|
| POST | `/api/auth/register` | `{name, email, password}` → 201 `{accessToken, tokenType, expiresAt, user}` |
| POST | `/api/auth/login` | `{email, password}` → 200, тот же ответ |
| GET | `/api/users/me` | текущий пользователь, нужен `Authorization: Bearer <accessToken>` |

Все остальные `/api/**` требуют токен. В Swagger UI — кнопка **Authorize**.

На фронте страницы `/login` и `/register` вызывают server actions; токен хранится в httpOnly-cookie `session`,
`src/proxy.ts` подставляет его в `Authorization` для браузерных запросов к `/api/*` и отправляет без сессии на `/login`.

## Соглашения

- Пакеты бекенда — по фичам: `com.expensetracker.<feature>` (controller/service/repository/model рядом).
- Модули бекенда общаются между собой только через CQRS-шины (`CommandBus`/`QueryBus` из `com.expensetracker.common.cqrs`)
  и публичный пакет `<feature>.api` (команды, запросы, view-модели, исключения).
- Фронтенд построен по Feature-Sliced Design: `app` (роутинг Next.js) → `views` (страницы) → `widgets` → `features` → `entities` → `shared`;
  импорт только из нижележащих слоёв и через публичный API слайса (`index.ts`). Подробнее — в `CLAUDE.md`.
- shadcn-компоненты добавляются через `npx shadcn@latest add <component>` в `frontend/src/shared/ui`.
- Тесты бекенда используют Testcontainers (нужен запущенный Docker).
