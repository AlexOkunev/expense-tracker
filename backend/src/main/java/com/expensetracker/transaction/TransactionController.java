package com.expensetracker.transaction;

import com.expensetracker.common.cqrs.CommandBus;
import com.expensetracker.common.cqrs.QueryBus;
import com.expensetracker.transaction.api.CreateTransactionCommand;
import com.expensetracker.transaction.api.DeleteTransactionCommand;
import com.expensetracker.transaction.api.FindTransactionsQuery;
import com.expensetracker.transaction.api.GetTransactionQuery;
import com.expensetracker.transaction.api.GetTransactionSummaryQuery;
import com.expensetracker.transaction.api.TransactionPage;
import com.expensetracker.transaction.api.TransactionSummary;
import com.expensetracker.transaction.api.TransactionType;
import com.expensetracker.transaction.api.TransactionView;
import com.expensetracker.transaction.api.UpdateTransactionCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * CRUD транзакций текущего пользователя. Работает только через {@link CommandBus}/{@link QueryBus};
 * владелец — всегда {@code sub} из JWT, клиент userId не передаёт.
 * <p>
 * Ограничения на {@code @PathVariable}/{@code @RequestParam} проверяет встроенная method validation Spring MVC
 * ({@code @Validated} на классе не нужен — иначе валидация выполнится дважды).
 */
@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transactions", description = "Доходы и расходы текущего пользователя")
class TransactionController {

    static final String OBJECT_ID = "^[0-9a-f]{24}$";
    static final String OBJECT_ID_MESSAGE = "некорректный идентификатор";

    private final CommandBus commandBus;
    private final QueryBus queryBus;

    TransactionController(CommandBus commandBus, QueryBus queryBus) {
        this.commandBus = commandBus;
        this.queryBus = queryBus;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать транзакцию")
    TransactionView create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TransactionRequest request) {
        return commandBus.send(new CreateTransactionCommand(jwt.getSubject(), request.type(), request.amount(),
                request.categoryId(), request.date(), request.description()));
    }

    @GetMapping
    @Operation(summary = "Транзакции текущего пользователя",
            description = "От новых к старым по дате операции. Фильтры необязательны и комбинируются через И")
    TransactionPage find(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Начало периода включительно")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Конец периода включительно")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) @Pattern(regexp = OBJECT_ID, message = OBJECT_ID_MESSAGE) String categoryId,
            @RequestParam(required = false) TransactionType type,
            @Parameter(description = "Номер страницы с нуля")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return queryBus.ask(new FindTransactionsQuery(jwt.getSubject(), from, to, categoryId, type, page, size));
    }

    @GetMapping("/summary")
    @Operation(summary = "Итоги за период",
            description = "Суммы доходов и расходов, баланс и разбивка по категориям. Обе границы включительно, "
                    + "период не длиннее одного года")
    TransactionSummary summary(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Начало периода включительно")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Конец периода включительно")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return queryBus.ask(new GetTransactionSummaryQuery(jwt.getSubject(), from, to));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Транзакция по id")
    TransactionView get(@AuthenticationPrincipal Jwt jwt,
                        @PathVariable @Pattern(regexp = OBJECT_ID, message = OBJECT_ID_MESSAGE) String id) {
        return queryBus.ask(new GetTransactionQuery(jwt.getSubject(), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Изменить транзакцию", description = "Полностью заменяет все поля")
    TransactionView update(@AuthenticationPrincipal Jwt jwt,
                           @PathVariable @Pattern(regexp = OBJECT_ID, message = OBJECT_ID_MESSAGE) String id,
                           @Valid @RequestBody TransactionRequest request) {
        return commandBus.send(new UpdateTransactionCommand(jwt.getSubject(), id, request.type(), request.amount(),
                request.categoryId(), request.date(), request.description()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить транзакцию")
    void delete(@AuthenticationPrincipal Jwt jwt,
                @PathVariable @Pattern(regexp = OBJECT_ID, message = OBJECT_ID_MESSAGE) String id) {
        commandBus.send(new DeleteTransactionCommand(jwt.getSubject(), id));
    }
}
