package com.expensetracker.category.api;

/**
 * Категория не найдена. Бросается и тогда, когда категория существует, но принадлежит другому пользователю, —
 * чтобы не раскрывать факт её существования.
 */
public class CategoryNotFoundException extends RuntimeException {

    public CategoryNotFoundException(String id) {
        super("Категория " + id + " не найдена");
    }
}
