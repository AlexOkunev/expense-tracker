package com.expensetracker.user.api;

public class EmailAlreadyUsedException extends RuntimeException {

    public EmailAlreadyUsedException(String email) {
        super("Пользователь с email " + email + " уже зарегистрирован");
    }
}
