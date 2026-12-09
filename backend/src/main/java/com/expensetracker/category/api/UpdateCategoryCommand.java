package com.expensetracker.category.api;

import com.expensetracker.common.cqrs.Command;

/**
 * Полностью заменить имя, цвет и иконку категории пользователя.
 *
 * @param userId     владелец категории — изменить чужую категорию нельзя
 * @param categoryId изменяемая категория
 * @throws CategoryNotFoundException      если категории нет или она принадлежит другому пользователю
 * @throws CategoryAlreadyExistsException если новое имя занято другой категорией пользователя
 */
public record UpdateCategoryCommand(String userId, String categoryId, String name, String color, String icon)
        implements Command<CategoryView> {
}
