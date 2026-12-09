package com.expensetracker.transaction.api;

import com.expensetracker.common.cqrs.Command;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Полностью заменить поля транзакции пользователя.
 *
 * @param userId        владелец транзакции — изменить чужую транзакцию нельзя
 * @param transactionId изменяемая транзакция
 * @param categoryId    категория — должна принадлежать пользователю
 * @throws TransactionNotFoundException если транзакции нет или она принадлежит другому пользователю
 * @throws com.expensetracker.category.api.CategoryNotFoundException если категории нет или она чужая
 */
public record UpdateTransactionCommand(String userId, String transactionId, TransactionType type, BigDecimal amount,
                                       String categoryId, LocalDate date, String description)
        implements Command<TransactionView> {
}
