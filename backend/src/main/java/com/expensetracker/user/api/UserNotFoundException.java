package com.expensetracker.user.api;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String id) {
        super("Пользователь " + id + " не найден");
    }
}
