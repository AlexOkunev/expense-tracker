package com.expensetracker.category.api;

/**
 * У пользователя уже есть категория с таким именем (сравнение без учёта регистра).
 */
public class CategoryAlreadyExistsException extends RuntimeException {

    public CategoryAlreadyExistsException(String name) {
        super("Категория «" + name + "» уже существует");
    }
}
