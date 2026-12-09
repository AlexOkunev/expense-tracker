package com.expensetracker.common.cqrs;

/**
 * Шина запросов — единственный способ для модуля прочитать данные другого модуля.
 */
public interface QueryBus {

    <R> R ask(Query<R> query);
}
