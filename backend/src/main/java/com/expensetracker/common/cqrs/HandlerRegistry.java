package com.expensetracker.common.cqrs;

import org.springframework.aop.support.AopUtils;
import org.springframework.core.ResolvableType;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Реестр обработчиков: тип сообщения (команды/запроса) → обработчик.
 * Тип сообщения определяется по первому generic-параметру интерфейса обработчика.
 */
final class HandlerRegistry<H> {

    private final Map<Class<?>, H> handlers = new HashMap<>();
    private final String kind;

    HandlerRegistry(Class<?> handlerInterface, Collection<? extends H> beans, String kind) {
        this.kind = kind;
        for (H handler : beans) {
            Class<?> messageType = resolveMessageType(handlerInterface, handler);
            H previous = handlers.putIfAbsent(messageType, handler);
            if (previous != null) {
                throw new IllegalStateException("Для %s %s зарегистрировано несколько обработчиков: %s и %s"
                        .formatted(kind, messageType.getName(),
                                previous.getClass().getName(), handler.getClass().getName()));
            }
        }
    }

    H get(Class<?> messageType) {
        H handler = handlers.get(messageType);
        if (handler == null) {
            throw new IllegalStateException("Не найден обработчик для %s %s".formatted(kind, messageType.getName()));
        }
        return handler;
    }

    private static Class<?> resolveMessageType(Class<?> handlerInterface, Object handler) {
        Class<?> targetClass = AopUtils.getTargetClass(handler);
        Class<?> messageType = ResolvableType.forClass(targetClass).as(handlerInterface).getGeneric(0).resolve();
        if (messageType == null) {
            throw new IllegalStateException("Не удалось определить тип сообщения для обработчика " + targetClass.getName());
        }
        return messageType;
    }
}
