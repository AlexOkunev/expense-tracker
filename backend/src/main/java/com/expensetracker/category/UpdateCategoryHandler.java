package com.expensetracker.category;

import com.expensetracker.category.api.CategoryView;
import com.expensetracker.category.api.UpdateCategoryCommand;
import com.expensetracker.common.cqrs.CommandHandler;
import org.springframework.stereotype.Component;

@Component
class UpdateCategoryHandler implements CommandHandler<UpdateCategoryCommand, CategoryView> {

    private final CategoryService categoryService;

    UpdateCategoryHandler(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    public CategoryView handle(UpdateCategoryCommand command) {
        return categoryService.update(command.userId(), command.categoryId(),
                command.name(), command.color(), command.icon()).toView();
    }
}
