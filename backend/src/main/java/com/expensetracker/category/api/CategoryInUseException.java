package com.expensetracker.category.api;

/**
 * Категорию нельзя удалить: в ней есть транзакции пользователя.
 */
public class CategoryInUseException extends RuntimeException {

    public CategoryInUseException(String name) {
        super("В категории «" + name + "» есть транзакции — сначала удалите или перенесите их");
    }
}
