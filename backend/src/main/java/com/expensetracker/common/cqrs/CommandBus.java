package com.expensetracker.common.cqrs;

/**
 * Шина команд — единственный способ для модуля изменить состояние другого модуля.
 */
public interface CommandBus {

    <R> R send(Command<R> command);
}
