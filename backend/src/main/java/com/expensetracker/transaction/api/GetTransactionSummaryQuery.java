package com.expensetracker.transaction.api;

import com.expensetracker.common.cqrs.Query;

import java.time.LocalDate;

/**
 * Итоги по транзакциям пользователя за период: суммы доходов и расходов и разбивка по категориям.
 *
 * @param from начало периода включительно
 * @param to   конец периода включительно
 * @throws InvalidDateRangeException если {@code from} позже {@code to}
 */
public record GetTransactionSummaryQuery(String userId, LocalDate from, LocalDate to)
        implements Query<TransactionSummary> {
}
