package com.expensetracker.common.cqrs;

/**
 * Запрос — чтение данных без изменения состояния. Обрабатывается ровно одним {@link QueryHandler}.
 *
 * @param <R> тип результата запроса
 */
public interface Query<R> {
}
