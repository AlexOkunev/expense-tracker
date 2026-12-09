package com.expensetracker.category.api;

import java.time.Instant;

/**
 * Публичное представление категории трат. Наружу модуля отдаётся только оно, а не документ {@code Category}.
 *
 * @param color цвет в формате {@code #RRGGBB} (верхний регистр)
 * @param icon  идентификатор иконки lucide в kebab-case, например {@code shopping-cart}
 */
public record CategoryView(String id, String name, String color, String icon, Instant createdAt) {
}
