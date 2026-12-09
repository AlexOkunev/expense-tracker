package com.expensetracker.user.api;

import com.expensetracker.common.cqrs.Query;

import java.util.Optional;

/**
 * Найти учётные данные пользователя по email (регистр не учитывается).
 */
public record FindUserCredentialsByEmailQuery(String email) implements Query<Optional<UserCredentials>> {
}
