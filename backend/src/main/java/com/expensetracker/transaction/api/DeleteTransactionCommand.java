package com.expensetracker.transaction.api;

import com.expensetracker.common.cqrs.Command;

/**
 * Удалить транзакцию пользователя. Результата нет — обработчик возвращает {@code null}.
 *
 * @param userId        владелец транзакции — удалить чужую транзакцию нельзя
 * @param transactionId удаляемая транзакция
 * @throws TransactionNotFoundException если транзакции нет или она принадлежит другому пользователю
 */
public record DeleteTransactionCommand(String userId, String transactionId) implements Command<Void> {
}
