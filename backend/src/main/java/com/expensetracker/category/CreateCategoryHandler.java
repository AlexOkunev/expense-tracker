package com.expensetracker.category;

import com.expensetracker.category.api.CategoryView;
import com.expensetracker.category.api.CreateCategoryCommand;
import com.expensetracker.common.cqrs.CommandHandler;
import org.springframework.stereotype.Component;

@Component
class CreateCategoryHandler implements CommandHandler<CreateCategoryCommand, CategoryView> {

    private final CategoryService categoryService;

    CreateCategoryHandler(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    public CategoryView handle(CreateCategoryCommand command) {
        return categoryService.create(command.userId(), command.name(), command.color(), command.icon()).toView();
    }
}
