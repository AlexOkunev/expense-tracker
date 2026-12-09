package com.expensetracker.transaction.api;

import com.expensetracker.common.cqrs.Query;

/**
 * Есть ли у пользователя транзакции в категории. Модуль категорий спрашивает это перед удалением категории.
 */
public record ExistsTransactionsByCategoryQuery(String userId, String categoryId) implements Query<Boolean> {
}
