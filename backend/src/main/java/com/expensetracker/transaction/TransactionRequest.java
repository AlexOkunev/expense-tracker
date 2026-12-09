package com.expensetracker.transaction;

import com.expensetracker.transaction.api.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Тело запроса на создание ({@code POST}) и полную замену ({@code PUT}) транзакции.
 */
public record TransactionRequest(
        @NotNull
        @Schema(example = "EXPENSE")
        TransactionType type,

        @NotNull
        @DecimalMin(value = "0.01", message = "должна быть больше нуля")
        @Digits(integer = 12, fraction = 2, message = "не больше 12 цифр до запятой и 2 после")
        @Schema(example = "1499.90", description = "Сумма больше нуля; направление задаёт type")
        BigDecimal amount,

        @NotNull
        @Pattern(regexp = TransactionController.OBJECT_ID, message = TransactionController.OBJECT_ID_MESSAGE)
        @Schema(example = "6650f1c2a3b4c5d6e7f80912")
        String categoryId,

        @NotNull
        @Schema(example = "2026-12-08", description = "Дата операции")
        LocalDate date,

        @Size(max = 200)
        @Schema(example = "Продукты на неделю")
        String description
) {
}
