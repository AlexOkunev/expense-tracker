package com.expensetracker.user.api;

import java.time.Instant;

/**
 * Публичное представление пользователя (без чувствительных данных).
 */
public record UserView(String id, String name, String email, Role role, Instant createdAt) {
}
