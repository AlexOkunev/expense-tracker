package com.expensetracker.user.api;

import com.expensetracker.common.cqrs.Query;

/**
 * Получить пользователя по id.
 *
 * @throws UserNotFoundException если пользователя нет
 */
public record GetUserByIdQuery(String id) implements Query<UserView> {
}
