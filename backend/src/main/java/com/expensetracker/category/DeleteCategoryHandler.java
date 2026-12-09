package com.expensetracker.category;

import com.expensetracker.category.api.DeleteCategoryCommand;
import com.expensetracker.common.cqrs.CommandHandler;
import org.springframework.stereotype.Component;

@Component
class DeleteCategoryHandler implements CommandHandler<DeleteCategoryCommand, Void> {

    private final CategoryService categoryService;

    DeleteCategoryHandler(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    public Void handle(DeleteCategoryCommand command) {
        categoryService.delete(command.userId(), command.categoryId());
        return null;
    }
}
