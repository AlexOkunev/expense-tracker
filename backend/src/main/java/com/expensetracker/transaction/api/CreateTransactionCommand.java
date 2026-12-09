package com.expensetracker.transaction.api;

import com.expensetracker.common.cqrs.Command;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Создать транзакцию пользователя. Сумма округляется до двух знаков, описание обрезается по краям
 * (пустое становится {@code null}).
 *
 * @param userId     владелец транзакции
 * @param categoryId категория — должна принадлежать пользователю
 * @throws com.expensetracker.category.api.CategoryNotFoundException если категории нет или она чужая
 */
public record CreateTransactionCommand(String userId, TransactionType type, BigDecimal amount, String categoryId,
                                       LocalDate date, String description) implements Command<TransactionView> {
}
