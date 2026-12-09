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
 * Реестр обработчиков собирается после создания всех синглтонов — см. {@link SpringCommandBus}.
 */
@Component
public class SpringQueryBus implements QueryBus, SmartInitializingSingleton {

    private static final Logger log = LoggerFactory.getLogger(SpringQueryBus.class);

    private final Supplier<List<QueryHandler<?, ?>>> handlers;
    private volatile HandlerRegistry<QueryHandler<?, ?>> registry;

    @Autowired
    public SpringQueryBus(ObjectProvider<QueryHandler<?, ?>> handlers) {
        this.handlers = () -> handlers.orderedStream().toList();
    }

    /** Для тестов без Spring-контекста: реестр строится сразу. */
    public SpringQueryBus(List<QueryHandler<?, ?>> handlers) {
        this.handlers = () -> handlers;
        registry();
    }

    @Override
    public void afterSingletonsInstantiated() {
        registry();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R ask(Query<R> query) {
        log.debug("Запрос {}", query.getClass().getSimpleName());
        var handler = (QueryHandler<Query<R>, R>) registry().get(query.getClass());
        return handler.handle(query);
    }

    private HandlerRegistry<QueryHandler<?, ?>> registry() {
        HandlerRegistry<QueryHandler<?, ?>> current = registry;
        if (current == null) {
            synchronized (this) {
                current = registry;
                if (current == null) {
                    current = new HandlerRegistry<>(QueryHandler.class, handlers.get(), "запроса");
                    registry = current;
                }
            }
        }
        return current;
    }
}
