package com.expensetracker.common.cqrs;

/**
 * Команда — намерение изменить состояние. Обрабатывается ровно одним {@link CommandHandler}.
 *
 * @param <R> тип результата выполнения команды
 */
public interface Command<R> {
}
