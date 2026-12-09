package com.expensetracker.transaction.api;

import java.util.List;

/**
 * Страница транзакций. Свой record вместо Spring {@code Page} — чтобы схема OpenAPI была стабильной.
 *
 * @param page          номер страницы с нуля
 * @param size          размер страницы
 * @param totalElements всего транзакций под фильтром
 * @param totalPages    всего страниц под фильтром
 */
public record TransactionPage(List<TransactionView> items, int page, int size, long totalElements, int totalPages) {
}
