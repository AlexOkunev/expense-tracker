package com.expensetracker.transaction.api;

/**
 * Транзакция не найдена. Бросается и тогда, когда транзакция существует, но принадлежит другому пользователю, —
 * чтобы не раскрывать факт её существования.
 */
public class TransactionNotFoundException extends RuntimeException {

    public TransactionNotFoundException(String id) {
        super("Транзакция " + id + " не найдена");
    }
}
