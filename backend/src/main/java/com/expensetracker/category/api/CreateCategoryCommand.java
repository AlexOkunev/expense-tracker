package com.expensetracker.category.api;

import com.expensetracker.common.cqrs.Command;

/**
 * Создать категорию для пользователя. Имя обрезается по краям, цвет приводится к верхнему регистру.
 *
 * @param userId владелец категории
 * @param color  цвет {@code #RRGGBB}
 * @param icon   идентификатор иконки lucide в kebab-case
 * @throws CategoryAlreadyExistsException если у пользователя уже есть категория с таким именем (без учёта регистра)
 * @throws com.expensetracker.user.api.UserNotFoundException если пользователя нет
 */
public record CreateCategoryCommand(String userId, String name, String color, String icon)
        implements Command<CategoryView> {
}
