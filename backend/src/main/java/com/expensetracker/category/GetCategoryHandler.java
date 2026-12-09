package com.expensetracker.category;

import com.expensetracker.category.api.CategoryView;
import com.expensetracker.category.api.GetCategoryQuery;
import com.expensetracker.common.cqrs.QueryHandler;
import org.springframework.stereotype.Component;

@Component
class GetCategoryHandler implements QueryHandler<GetCategoryQuery, CategoryView> {

    private final CategoryService categoryService;

    GetCategoryHandler(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    public CategoryView handle(GetCategoryQuery query) {
        return categoryService.getOwned(query.userId(), query.categoryId()).toView();
    }
}
