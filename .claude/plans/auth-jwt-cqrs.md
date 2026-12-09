# План: пользователи + JWT-авторизация в backend

## Context
Бэкенд — пустой scaffold (Spring Boot 4.2, Mongo, springdoc). Нужно добавить модуль пользователя (документ, репозиторий, сервис) и отдельный модуль авторизации с JWT: регистрация и логин. Решения пользователя: **только access-токен** (без refresh/logout), токен возвращается **в JSON-ответе**, клиент шлёт `Authorization: Bearer <token>`.

## Подход
Spring Security + `oauth2-resource-server` (Nimbus): токены подписываются HS256 через `NimbusJwtEncoder`, проверяются стандартным `JwtDecoder` — без сторонних jjwt и самописных фильтров. Пароли — `BCryptPasswordEncoder`.

## CQRS между модулями
Модули общаются **только через команды/запросы**, а не прямыми вызовами сервисов друг друга. Лёгкая собственная реализация (без Axon — для монолита избыточно).

`com.expensetracker.common.cqrs`:
- `Command<R>`, `Query<R>` — маркерные интерфейсы с типом результата.
- `CommandHandler<C extends Command<R>, R>`, `QueryHandler<Q extends Query<R>, R>` — `R handle(C)`.
- `CommandBus.send(Command<R>) : R`, `QueryBus.ask(Query<R>) : R`.
- `SpringCommandBus` / `SpringQueryBus`: на старте собирают все бины-хэндлеры, определяют тип команды через `ResolvableType`, падают при дублях; при отсутствии хэндлера — `IllegalStateException`. Логирование отправки в DEBUG.

Публичный контракт модуля пользователя — пакет `com.expensetracker.user.api` (единственное, что импортирует auth):
- `RegisterUserCommand(name, email, passwordHash) → UserView`
- `FindUserCredentialsByEmailQuery(email) → Optional<UserCredentials>` (id, email, name, role, passwordHash, enabled — только для auth)
- `GetUserByIdQuery(id) → UserView`
- `UserView(id, name, email, role, createdAt)`, `Role`, `EmailAlreadyUsedException`, `UserNotFoundException`.

Хэширование пароля — забота auth: он хэширует BCrypt и отправляет готовый `passwordHash`; user-модуль про пароли ничего не знает.

## Зависимости (`backend/pom.xml`)
- `spring-boot-starter-security`
- `spring-boot-starter-oauth2-resource-server`
- test: `spring-boot-starter-security-test`

## Модуль `com.expensetracker.user`
- `User` (`@Document("users")`): `id` (String), `name`, `email` (`@Indexed(unique = true)`, хранится в lower-case), `passwordHash`, `role` (enum `Role { USER, ADMIN }`, по умолчанию USER), `enabled` (boolean), `createdAt` (`@CreatedDate`), `updatedAt` (`@LastModifiedDate`), `@Version version`.
- `UserRepository extends MongoRepository<User, String>`: `findByEmail`, `existsByEmail`.
- `UserService` (package-private логика): `register(name, email, passwordHash)` — нормализует email, проверяет уникальность (→ `EmailAlreadyUsedException`), `findByEmail`, `getById`.
- Хэндлеры `RegisterUserHandler`, `FindUserCredentialsByEmailHandler`, `GetUserByIdHandler` — делегируют в `UserService`, маппят в `UserView`/`UserCredentials`.
- `UserController` `GET /api/users/me` → через `QueryBus` `GetUserByIdQuery(jwt.sub)` → `UserView` — для проверки работы токена.
- `@EnableMongoAuditing` — в `com.expensetracker.config.MongoConfig`.

## Модуль `com.expensetracker.auth`
- `JwtProperties` (`@ConfigurationProperties("app.jwt")`): `secret` (≥ 32 байт), `ttl` (Duration, по умолчанию 24h), `issuer`.
- `JwtService`: `issue(User)` → JWT с `sub`=userId, `email`, `name`, `roles`, `iat`/`exp`/`iss`; возвращает токен и `expiresAt`.
- `AuthService`: `register(RegisterRequest)` → хэширует пароль, `commandBus.send(RegisterUserCommand)`, сразу выдаёт токен; `login(LoginRequest)` → `queryBus.ask(FindUserCredentialsByEmailQuery)`, сверяет BCrypt, проверяет `enabled`; при ошибке — `BadCredentialsException` (одинаковая для «нет пользователя» и «неверный пароль»). Auth не импортирует ничего из `user`, кроме `user.api`.
- `AuthController`:
  - `POST /api/auth/register` → 201 `AuthResponse`
  - `POST /api/auth/login` → 200 `AuthResponse`
- DTO (records + Jakarta Validation): `RegisterRequest(name @NotBlank @Size≤100, email @Email @NotBlank, password @Size(8..72))`, `LoginRequest(email, password)`, `AuthResponse(accessToken, tokenType="Bearer", expiresAt, user: UserResponse)`.

## Конфигурация безопасности `com.expensetracker.config.SecurityConfig`
- Stateless, CSRF off, `httpBasic`/`formLogin` off.
- `permitAll`: `/api/auth/**`, `/actuator/health/**`, `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html`; остальное — `authenticated()`.
- `oauth2ResourceServer(jwt)` с `JwtDecoder` (`NimbusJwtDecoder.withSecretKey`, HS256) и `JwtEncoder` (`NimbusJwtEncoder` + `ImmutableSecret`); конвертер ролей из claim `roles` → `ROLE_*`.
- `PasswordEncoder` bean = BCrypt.
- CORS не добавлять (см. CLAUDE.md).

## Ошибки — `com.expensetracker.config.GlobalExceptionHandler` (`@RestControllerAdvice`, `ProblemDetail`)
- `EmailAlreadyUsedException` → 409; `BadCredentialsException` / disabled → 401; `MethodArgumentNotValidException` → 400 с полями; `DuplicateKeyException` (гонка уникального индекса) → 409.

## OpenAPI
В `OpenApiConfig` добавить `SecurityScheme` `bearerAuth` (HTTP bearer, JWT) + глобальный `SecurityRequirement`, чтобы в Swagger UI была кнопка Authorize; auth-эндпоинты помечены без требования.

## Конфиг/окружение
- `application.yaml`: `app.jwt.secret: ${JWT_SECRET:}`, `ttl: 24h`, `issuer: expense-tracker`. Валидация на старте: пустой/короткий секрет → приложение не стартует.
- `application-dev.yaml`: dev-секрет по умолчанию, чтобы локальный запуск работал без env.
- `.env.example`: `JWT_SECRET=change-me-...` (≥32 символа); `compose.yaml`: `JWT_SECRET: ${JWT_SECRET:?set in .env}` для backend.
- Тесты: секрет в `src/test/resources/application.yaml` или через `@SpringBootTest(properties=...)`.

## Тесты (Testcontainers, по шаблону `ExpenseTrackerApplicationTests`)
`AuthControllerIT` (`@SpringBootTest` + `@AutoConfigureMockMvc`):
- регистрация → 201, токен есть, в БД хэш ≠ пароль;
- повторная регистрация с тем же email (в другом регистре) → 409;
- логин верный → 200; неверный пароль / неизвестный email → 401;
- невалидный запрос → 400;
- `GET /api/users/me` без токена → 401, с токеном → 200 и корректный пользователь.

Юнит-тест `SpringCommandBus`/`SpringQueryBus`: маршрутизация по типу, ошибка при дубле и отсутствии хэндлера.

## Документация
Обновить `CLAUDE.md` (раздел Architecture: auth, `JWT_SECRET`) и README, если там есть список env.

## Проверка
1. `cd backend && ./mvnw test` (Docker запущен).
2. `docker compose -f compose.yaml -f compose.dev.yaml up --build --watch`, затем curl: `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/users/me` с Bearer; Swagger UI → Authorize.
3. Фронтенд: `npm run gen:api` при запущенном бэкенде — обновить `schema.d.ts` (UI-часть авторизации в этот план не входит).
