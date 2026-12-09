package com.expensetracker.transaction.api;

import com.expensetracker.common.cqrs.Query;

import java.time.LocalDate;

/**
 * Страница транзакций пользователя, от новых к старым (по дате операции, затем по времени создания).
 * Фильтры со значением {@code null} не применяются.
 *
 * @param from       начало периода включительно
 * @param to         конец периода включительно
 * @param categoryId только транзакции этой категории
 * @param type       только транзакции этого типа
 * @param page       номер страницы с нуля
 * @param size       размер страницы
 * @throws InvalidDateRangeException если {@code from} позже {@code to}
 */
public record FindTransactionsQuery(String userId, LocalDate from, LocalDate to, String categoryId,
                                    TransactionType type, int page, int size) implements Query<TransactionPage> {
}
