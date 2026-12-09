# План: модуль категорий трат (backend)

## Context
Авторизация (JWT, `/api/auth/**`, `/api/users/me`) уже есть. Следующий шаг — категории трат: у каждого пользователя свой набор категорий (имя, цвет, иконка). Нужны сущность, сервис (create / list / update / delete), защищённый контроллер и валидация аннотациями на DTO и параметрах контроллера. Модуль строится по CQRS-архитектуре проекта (`common.cqrs`), т.к. позже модуль трат будет обращаться к категориям только через шины.

## Решения по умолчанию
- **Цвет** — HEX `#RRGGBB` (`@Pattern("^#[0-9A-Fa-f]{6}$")`), хранится в верхнем регистре.
- **Иконка** — идентификатор иконки lucide (фронт на shadcn/lucide), kebab-case: `@Pattern("^[a-z0-9]+(-[a-z0-9]+)*$")`, `@Size(max = 50)`.
- **Имя** — `@NotBlank @Size(max = 50)`, `strip()` при сохранении; **уникально в рамках пользователя без учёта регистра** (составной уникальный индекс `userId + normalizedName`) → 409 при дубле.
- **Чужая категория** (get/update/delete по id другого пользователя) → **404**, а не 403, чтобы не раскрывать существование.
- Обновление — `PUT` (полная замена name/color/icon), удаление — `204 No Content`.

## CQRS: как устроено взаимодействие

Существующая инфраструктура (`backend/src/main/java/com/expensetracker/common/cqrs/`), её не меняем:
- `Command<R>` / `Query<R>` — маркерные интерфейсы сообщений, `R` — тип результата.
- `CommandHandler<C, R>` / `QueryHandler<Q, R>` — обработчики; любой Spring-бин, реализующий их, автоматически попадает в `SpringCommandBus` / `SpringQueryBus` (они получают `List<…Handler>` в конструкторе).
- `HandlerRegistry` по первому generic-параметру обработчика строит карту «класс сообщения → обработчик»; дубль обработчика — ошибка на старте, отсутствие — `IllegalStateException` при вызове.
- `CommandBus.send(cmd)` / `QueryBus.ask(q)` находят обработчик по `cmd.getClass()` и синхронно вызывают `handle(...)` в том же потоке; исключения обработчика пробрасываются как есть (→ `GlobalExceptionHandler`).

Модуль категорий повторяет паттерн модуля `user` (`UserController` → `QueryBus` → `GetUserByIdHandler` → `UserService`):

```
HTTP ─► CategoryController ──send/ask──► Command/QueryBus ──► *Handler ──► CategoryService ──► CategoryRepository ──► Mongo
              │  (валидация DTO,                                  │
              │   userId из JWT)                                  └─ для Create: QueryBus.ask(GetUserByIdQuery) — модуль user
```

### Публичный контракт — пакет `category.api` (public)
Это всё, что видят другие модули (в первую очередь будущий модуль трат). Все сообщения несут `userId` — проверка владения встроена в контракт, а не оставлена вызывающему.

| Класс | Тип | Результат | Назначение |
|---|---|---|---|
| `CreateCategoryCommand(userId, name, color, icon)` | `Command<CategoryView>` | созданная категория | создать |
| `UpdateCategoryCommand(userId, categoryId, name, color, icon)` | `Command<CategoryView>` | обновлённая | изменить свою категорию |
| `DeleteCategoryCommand(userId, categoryId)` | `Command<Void>` | `null` | удалить свою категорию |
| `FindCategoriesByUserQuery(userId)` | `Query<List<CategoryView>>` | список, по имени | все категории пользователя |
| `GetCategoryQuery(userId, categoryId)` | `Query<CategoryView>` | категория | одна категория; модуль трат будет так проверять, что категория существует и принадлежит пользователю |
| `CategoryView(id, name, color, icon, createdAt)` | record | — | read-модель, наружу никогда не отдаётся `Category` |
| `CategoryNotFoundException`, `CategoryAlreadyExistsException` | `RuntimeException` | — | ошибки контракта, документируются `@throws` в javadoc сообщений (как в `RegisterUserCommand`) |

### Обработчики — пакет `category` (package-private `@Component`)
Тонкие адаптеры «сообщение → вызов сервиса → `toView()`», по образцу `user/RegisterUserHandler.java`:
- `CreateCategoryHandler implements CommandHandler<CreateCategoryCommand, CategoryView>` → `categoryService.create(...)`
- `UpdateCategoryHandler implements CommandHandler<UpdateCategoryCommand, CategoryView>` → `categoryService.update(...)`
- `DeleteCategoryHandler implements CommandHandler<DeleteCategoryCommand, Void>` → `categoryService.delete(...)`, `return null`
- `FindCategoriesByUserHandler implements QueryHandler<FindCategoriesByUserQuery, List<CategoryView>>` → `categoryService.findAllByUser(...)`
- `GetCategoryHandler implements QueryHandler<GetCategoryQuery, CategoryView>` → `categoryService.getOwned(...)`

### Межмодульный вызов
`CategoryService.create` перед сохранением делает `queryBus.ask(new GetUserByIdQuery(userId))` — гарантирует, что категория привязывается к существующему пользователю (токен подписан, но пользователь мог быть удалён/отсутствовать в БД). Если нет — `UserNotFoundException` → 404 (уже обрабатывается). Репозиторий `user` напрямую не трогаем.

### Сценарий целиком (пример: `POST /api/categories`)
1. Spring Security проверяет Bearer JWT (иначе 401 до контроллера).
2. `@Valid CategoryRequest` → при ошибке `MethodArgumentNotValidException` → 400 с `errors`.
3. Контроллер: `commandBus.send(new CreateCategoryCommand(jwt.getSubject(), req.name(), req.color(), req.icon()))`.
4. `SpringCommandBus` по классу находит `CreateCategoryHandler` → `CategoryService.create`.
5. Сервис: `GetUserByIdQuery` через `QueryBus` → нормализация → проверка дубля → `save` (перехват `DuplicateKeyException` → `CategoryAlreadyExistsException`).
6. Обработчик возвращает `CategoryView` → контроллер отдаёт 201.

## Файлы

Новый пакет `backend/src/main/java/com/expensetracker/category/` (package-private, кроме `api`):

- `Category.java` — `@Document("categories")`, `@CompoundIndex(name = "user_name_uq", def = "{'userId': 1, 'normalizedName': 1}", unique = true)`; поля `id`, `userId`, `name`, `normalizedName`, `color`, `icon`, `@CreatedDate createdAt`, `@LastModifiedDate updatedAt`, `@Version version`; методы `update(name, color, icon)`, `toView()` — по образцу `user/User.java`.
- `CategoryRepository.java` — `MongoRepository<Category, String>`: `findAllByUserIdOrderByNormalizedNameAsc`, `findByIdAndUserId`, `existsByUserIdAndNormalizedName`.
- `CategoryService.java` — зависимости `CategoryRepository`, `QueryBus`; методы `create`, `findAllByUser`, `getOwned`, `update`, `delete`. Владение — через `findByIdAndUserId` (чужая = не найдена). Дубль при update проверяется, только если `normalizedName` изменился. Вызывается **только** из обработчиков.
- 5 обработчиков (см. выше).
- `CategoryRequest.java` — record для POST и PUT с аннотациями валидации.
- `CategoryController.java` — зависимости **только `CommandBus` и `QueryBus`** (не сервис), `@RestController @RequestMapping("/api/categories") @Tag(name = "Categories")`:
  - `POST /api/categories` → 201 → `CreateCategoryCommand`
  - `GET /api/categories` → `FindCategoriesByUserQuery`
  - `GET /api/categories/{id}` → `GetCategoryQuery` (нужен форме редактирования на фронте)
  - `PUT /api/categories/{id}` → `UpdateCategoryCommand`
  - `DELETE /api/categories/{id}` → 204 → `DeleteCategoryCommand`
  - `userId` = `@AuthenticationPrincipal Jwt jwt` → `jwt.getSubject()`; клиент `userId` не передаёт.
  - `@PathVariable @Pattern(regexp = "^[0-9a-f]{24}$") String id` — встроенная method validation Spring MVC (без `@Validated` на классе, чтобы не было двойной валидации) → `HandlerMethodValidationException`.
- `api/*` — 5 сообщений, `CategoryView`, 2 исключения.

Изменения в существующих файлах:
- `config/GlobalExceptionHandler.java` — `CategoryNotFoundException` → 404, `CategoryAlreadyExistsException` → 409; override `handleHandlerMethodValidationException` → 400 в том же формате `errors: {param: message}`, что и `handleMethodArgumentNotValid`.
- `SecurityConfig` не меняется: `/api/categories/**` уже под `anyRequest().authenticated()`.
- `CLAUDE.md` — в разделе CQRS упомянуть `category.api` как второй пример контракта.

## Тесты
`backend/src/test/java/com/expensetracker/category/CategoryControllerTests.java` (extends `AbstractIntegrationTest`, `@AutoConfigureMockMvc`, токен через `/api/auth/register`, `@BeforeEach` чистит `users` и `categories` через `remove`, не `drop`):
- без токена → 401;
- create → 201, цвет нормализован; list — только свои, отсортированы; get по id → 200;
- невалидное тело (пустое имя, цвет `red`, иконка `Bad Icon`) → 400 с `errors.name/color/icon`; невалидный id в пути → 400;
- дубль имени в другом регистре → 409; у другого пользователя то же имя — ок;
- update своей → 200; get/update/delete чужой или несуществующей → 404;
- delete → 204, категории нет в списке.

`CategoryQueryBusTests` (extends `AbstractIntegrationTest`): через `QueryBus.ask(new GetCategoryQuery(...))` — так модуль трат будет пользоваться контрактом; проверка, что чужой `userId` даёт `CategoryNotFoundException`. Заодно подтверждает, что все 5 обработчиков зарегистрированы (контекст поднялся без ошибок `HandlerRegistry`).

## Verification
1. `cd backend && ./mvnw test` (Docker запущен) — все тесты, включая `AuthControllerTests` и `CqrsBusTests`.
2. Запустить backend (`dev`-профиль), проверить эндпоинты в Swagger UI `/swagger-ui.html` с токеном из `/api/auth/login`; в DEBUG-логах видны строки `Команда CreateCategoryCommand` / `Запрос FindCategoriesByUserQuery` от шин.
3. При запущенном backend: `cd frontend && npm run gen:api` — обновить `schema.d.ts`, затем `npm run typecheck`.

## Чеклист реализации

### 1. Контракт `category.api`
- [x] `CategoryView(id, name, color, icon, createdAt)`
- [x] `CategoryNotFoundException`, `CategoryAlreadyExistsException`
- [x] `CreateCategoryCommand`, `UpdateCategoryCommand`, `DeleteCategoryCommand` (`Command<Void>`) с javadoc `@throws`
- [x] `FindCategoriesByUserQuery`, `GetCategoryQuery` с javadoc `@throws`

### 2. Доменная часть модуля `category`
- [x] `Category` — документ `categories`, составной уникальный индекс `userId + normalizedName`, аудит, `@Version`, `update(...)`, `toView()`
- [x] `CategoryRepository` — `findAllByUserIdOrderByNormalizedNameAsc`, `findByIdAndUserId`, `existsByUserIdAndNormalizedName`
- [x] `CategoryService` — `create` (с `GetUserByIdQuery` через `QueryBus`), `findAllByUser`, `getOwned`, `update`, `delete`; нормализация имени/цвета; перехват `DuplicateKeyException`

### 3. CQRS-обработчики
- [x] `CreateCategoryHandler`
- [x] `UpdateCategoryHandler`
- [x] `DeleteCategoryHandler` (возвращает `null`)
- [x] `FindCategoriesByUserHandler`
- [x] `GetCategoryHandler`

### 4. HTTP-слой
- [x] `CategoryRequest` — `@NotBlank/@Size` для имени, `@Pattern` для цвета и иконки
- [x] `CategoryController` — только `CommandBus`/`QueryBus`; POST (201), GET список, GET по id, PUT, DELETE (204); `userId` из `Jwt`; `@Pattern` на `@PathVariable id`
- [x] `GlobalExceptionHandler` — 404 для `CategoryNotFoundException`, 409 для `CategoryAlreadyExistsException`, override `handleHandlerMethodValidationException` → 400 с `errors`

### 5. Тесты
- [x] `CategoryControllerTests` — 401 без токена; create/list/get; 400 на тело и id; 409 на дубль в другом регистре; одинаковое имя у разных пользователей; update; 404 на чужую/несуществующую; delete → 204
- [x] `CategoryQueryBusTests` — `GetCategoryQuery` через `QueryBus`, чужой `userId` → `CategoryNotFoundException`

### 6. Документация и проверка
- [x] `CLAUDE.md` — упомянуть `category.api` в разделе CQRS
- [x] `cd backend && ./mvnw test` — всё зелёное
- [x] Ручная проверка в Swagger UI с токеном
- [x] `cd frontend && npm run gen:api` + `npm run typecheck`
