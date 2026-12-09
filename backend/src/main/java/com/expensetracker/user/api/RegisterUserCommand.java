package com.expensetracker.user.api;

import com.expensetracker.common.cqrs.Command;

/**
 * Создать пользователя. Пароль передаётся уже захэшированным.
 *
 * @throws EmailAlreadyUsedException если email занят
 */
public record RegisterUserCommand(String name, String email, String passwordHash) implements Command<UserView> {

    @Override
    public String toString() {
        return "RegisterUserCommand[email=" + email + "]";
    }
}
