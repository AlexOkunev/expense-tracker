package com.expensetracker.transaction.api;

import java.time.LocalDate;

/**
 * Начало периода фильтра позже его конца.
 */
public class InvalidDateRangeException extends RuntimeException {

    public InvalidDateRangeException(LocalDate from, LocalDate to) {
        super("Начало периода " + from + " позже конца " + to);
    }
}
