package com.expensetracker.category;

import com.expensetracker.category.api.CategoryView;
import com.expensetracker.category.api.FindCategoriesByUserQuery;
import com.expensetracker.common.cqrs.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class FindCategoriesByUserHandler implements QueryHandler<FindCategoriesByUserQuery, List<CategoryView>> {

    private final CategoryService categoryService;

    FindCategoriesByUserHandler(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    public List<CategoryView> handle(FindCategoriesByUserQuery query) {
        return categoryService.findAllByUser(query.userId()).stream()
                .map(Category::toView)
                .toList();
    }
}
