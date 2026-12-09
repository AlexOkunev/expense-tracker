package com.expensetracker.category.api;

import com.expensetracker.common.cqrs.Command;

/**
 * Удалить категорию пользователя. Результата нет — обработчик возвращает {@code null}.
 *
 * @param userId     владелец категории — удалить чужую категорию нельзя
 * @param categoryId удаляемая категория
 * @throws CategoryNotFoundException если категории нет или она принадлежит другому пользователю
 * @throws CategoryInUseException    если в категории есть транзакции
 */
public record DeleteCategoryCommand(String userId, String categoryId) implements Command<Void> {
}
