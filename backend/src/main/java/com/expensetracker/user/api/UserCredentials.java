package com.expensetracker.user.api;

/**
 * Учётные данные пользователя для модуля авторизации. Содержит хэш пароля — не отдавать наружу через API.
 */
public record UserCredentials(UserView user, String passwordHash, boolean enabled) {
}
