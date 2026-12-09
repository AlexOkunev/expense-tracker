package com.expensetracker.common.cqrs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Supplier;

/**
 * Обработчики получаем через {@link ObjectProvider} и собираем реестр после создания всех синглтонов:
 * иначе обработчик, который сам ходит в шину (межмодульный вызов), образует цикл бинов
 * «шина → обработчик → сервис → шина». Дубли обработчиков по-прежнему валят старт приложения.
 */
@Component
public class SpringCommandBus implements CommandBus, SmartInitializingSingleton {

    private static final Logger log = LoggerFactory.getLogger(SpringCommandBus.class);

    private final Supplier<List<CommandHandler<?, ?>>> handlers;
    private volatile HandlerRegistry<CommandHandler<?, ?>> registry;

    @Autowired
    public SpringCommandBus(ObjectProvider<CommandHandler<?, ?>> handlers) {
        this.handlers = () -> handlers.orderedStream().toList();
    }

    /** Для тестов без Spring-контекста: реестр строится сразу. */
    public SpringCommandBus(List<CommandHandler<?, ?>> handlers) {
        this.handlers = () -> handlers;
        registry();
    }

    @Override
    public void afterSingletonsInstantiated() {
        registry();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R send(Command<R> command) {
        log.debug("Команда {}", command.getClass().getSimpleName());
        var handler = (CommandHandler<Command<R>, R>) registry().get(command.getClass());
        return handler.handle(command);
    }

    private HandlerRegistry<CommandHandler<?, ?>> registry() {
        HandlerRegistry<CommandHandler<?, ?>> current = registry;
        if (current == null) {
            synchronized (this) {
                current = registry;
                if (current == null) {
                    current = new HandlerRegistry<>(CommandHandler.class, handlers.get(), "команды");
                    registry = current;
                }
            }
        }
        return current;
    }
}
