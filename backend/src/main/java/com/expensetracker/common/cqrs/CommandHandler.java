package com.expensetracker.common.cqrs;

/**
 * Обработчик команды. Реализации регистрируются как Spring-бины и автоматически подхватываются {@link CommandBus}.
 */
public interface CommandHandler<C extends Command<R>, R> {

    R handle(C command);
}
