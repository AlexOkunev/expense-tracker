package com.expensetracker.transaction.api;

import java.time.LocalDate;

/**
 * Некорректный период фильтра: начало позже конца или период длиннее допустимого.
 * {@link #field()} и {@link #fieldMessage()} попадают в {@code errors} ответа 400.
 */
public class InvalidDateRangeException extends RuntimeException {

    private final String field;
    private final String fieldMessage;

    private InvalidDateRangeException(String message, String field, String fieldMessage) {
        super(message);
        this.field = field;
        this.fieldMessage = fieldMessage;
    }

    public InvalidDateRangeException(LocalDate from, LocalDate to) {
        this("Начало периода " + from + " позже конца " + to, "from", "должна быть не позже даты окончания");
    }

    /** Период {@code from..to} длиннее одного года. */
    public static InvalidDateRangeException longerThanYear(LocalDate from, LocalDate to) {
        return new InvalidDateRangeException("Период " + from + " — " + to + " длиннее одного года",
                "to", "период должен быть не длиннее одного года");
    }

    public String field() {
        return field;
    }

    public String fieldMessage() {
        return fieldMessage;
    }
}
