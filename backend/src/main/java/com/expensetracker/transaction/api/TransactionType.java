package com.expensetracker.transaction.api;

/**
 * Тип транзакции. Сумма транзакции всегда положительна — направление движения денег задаёт тип.
 */
public enum TransactionType {
    /** Расход. */
    EXPENSE,
    /** Доход. */
    INCOME
}
