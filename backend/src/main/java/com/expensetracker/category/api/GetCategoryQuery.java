package com.expensetracker.category.api;

import com.expensetracker.common.cqrs.Query;

/**
 * Получить категорию пользователя по id. Другие модули (например, траты) используют этот запрос,
 * чтобы проверить, что категория существует и принадлежит пользователю.
 *
 * @throws CategoryNotFoundException если категории нет или она принадлежит другому пользователю
 */
public record GetCategoryQuery(String userId, String categoryId) implements Query<CategoryView> {
}
