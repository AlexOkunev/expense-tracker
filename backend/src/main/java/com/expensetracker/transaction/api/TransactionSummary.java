package com.expensetracker.transaction.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Итоги за период.
 *
 * @param from       начало периода включительно
 * @param to         конец периода включительно
 * @param income     сумма доходов
 * @param expense    сумма расходов (положительное число)
 * @param balance    {@code income - expense}
 * @param count      количество транзакций за период
 * @param categories суммы по категориям и типам, от большей к меньшей
 */
public record TransactionSummary(LocalDate from, LocalDate to, BigDecimal income, BigDecimal expense,
                                 BigDecimal balance, long count, List<CategoryTotal> categories) {

    /**
     * Сумма транзакций одного типа в одной категории.
     *
     * @param count количество транзакций
     */
    public record CategoryTotal(String categoryId, TransactionType type, BigDecimal total, long count) {
    }
}
