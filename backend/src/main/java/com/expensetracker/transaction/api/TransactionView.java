package com.expensetracker.transaction.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Публичное представление транзакции. Наружу модуля отдаётся только оно, а не документ {@code Transaction}.
 *
 * @param amount      сумма больше нуля, ровно два знака после запятой
 * @param categoryId  категория пользователя
 * @param date        дата операции (а не момент создания записи)
 * @param description необязательное описание; {@code null}, если не задано
 */
public record TransactionView(String id, TransactionType type, BigDecimal amount, String categoryId,
                              LocalDate date, String description, Instant createdAt) {
}
