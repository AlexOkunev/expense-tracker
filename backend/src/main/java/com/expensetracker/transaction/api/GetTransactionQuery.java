package com.expensetracker.transaction.api;

import com.expensetracker.common.cqrs.Query;

/**
 * Получить транзакцию пользователя по id.
 *
 * @throws TransactionNotFoundException если транзакции нет или она принадлежит другому пользователю
 */
public record GetTransactionQuery(String userId, String transactionId) implements Query<TransactionView> {
}
