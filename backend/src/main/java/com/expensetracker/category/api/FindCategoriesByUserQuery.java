package com.expensetracker.category.api;

import com.expensetracker.common.cqrs.Query;

import java.util.List;

/**
 * Все категории пользователя, отсортированные по имени. Если категорий нет — пустой список.
 */
public record FindCategoriesByUserQuery(String userId) implements Query<List<CategoryView>> {
}
