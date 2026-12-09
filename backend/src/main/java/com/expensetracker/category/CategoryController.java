package com.expensetracker.category;

import com.expensetracker.category.api.CategoryView;
import com.expensetracker.category.api.CreateCategoryCommand;
import com.expensetracker.category.api.DeleteCategoryCommand;
import com.expensetracker.category.api.FindCategoriesByUserQuery;
import com.expensetracker.category.api.GetCategoryQuery;
import com.expensetracker.category.api.UpdateCategoryCommand;
import com.expensetracker.common.cqrs.CommandBus;
import com.expensetracker.common.cqrs.QueryBus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CRUD категорий текущего пользователя. Работает только через {@link CommandBus}/{@link QueryBus};
 * владелец — всегда {@code sub} из JWT, клиент userId не передаёт.
 * <p>
 * Ограничения на {@code @PathVariable} проверяет встроенная method validation Spring MVC
 * ({@code @Validated} на классе не нужен — иначе валидация выполнится дважды).
 */
@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categories", description = "Категории трат текущего пользователя")
class CategoryController {

    private static final String OBJECT_ID = "^[0-9a-f]{24}$";
    private static final String OBJECT_ID_MESSAGE = "некорректный идентификатор";

    private final CommandBus commandBus;
    private final QueryBus queryBus;

    CategoryController(CommandBus commandBus, QueryBus queryBus) {
        this.commandBus = commandBus;
        this.queryBus = queryBus;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать категорию")
    CategoryView create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CategoryRequest request) {
        return commandBus.send(new CreateCategoryCommand(jwt.getSubject(),
                request.name(), request.color(), request.icon()));
    }

    @GetMapping
    @Operation(summary = "Все категории текущего пользователя", description = "Отсортированы по имени без учёта регистра")
    List<CategoryView> findAll(@AuthenticationPrincipal Jwt jwt) {
        return queryBus.ask(new FindCategoriesByUserQuery(jwt.getSubject()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Категория по id")
    CategoryView get(@AuthenticationPrincipal Jwt jwt,
                     @PathVariable @Pattern(regexp = OBJECT_ID, message = OBJECT_ID_MESSAGE) String id) {
        return queryBus.ask(new GetCategoryQuery(jwt.getSubject(), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Изменить категорию", description = "Полностью заменяет имя, цвет и иконку")
    CategoryView update(@AuthenticationPrincipal Jwt jwt,
                        @PathVariable @Pattern(regexp = OBJECT_ID, message = OBJECT_ID_MESSAGE) String id,
                        @Valid @RequestBody CategoryRequest request) {
        return commandBus.send(new UpdateCategoryCommand(jwt.getSubject(), id,
                request.name(), request.color(), request.icon()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить категорию")
    void delete(@AuthenticationPrincipal Jwt jwt,
                @PathVariable @Pattern(regexp = OBJECT_ID, message = OBJECT_ID_MESSAGE) String id) {
        commandBus.send(new DeleteCategoryCommand(jwt.getSubject(), id));
    }
}
