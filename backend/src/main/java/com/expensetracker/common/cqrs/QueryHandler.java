package com.expensetracker.common.cqrs;

/**
 * Обработчик запроса. Реализации регистрируются как Spring-бины и автоматически подхватываются {@link QueryBus}.
 */
public interface QueryHandler<Q extends Query<R>, R> {

    R handle(Q query);
}
