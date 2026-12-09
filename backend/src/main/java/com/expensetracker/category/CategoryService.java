package com.expensetracker.category;

import com.expensetracker.category.api.CategoryAlreadyExistsException;
import com.expensetracker.category.api.CategoryInUseException;
import com.expensetracker.category.api.CategoryNotFoundException;
import com.expensetracker.common.cqrs.QueryBus;
import com.expensetracker.transaction.api.ExistsTransactionsByCategoryQuery;
import com.expensetracker.user.api.GetUserByIdQuery;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Внутренняя логика модуля категорий. Вызывается только из обработчиков команд/запросов;
 * другие модули обращаются к категориям через {@code category.api}.
 */
@Service
class CategoryService {

    private final CategoryRepository repository;
    private final QueryBus queryBus;

    CategoryService(CategoryRepository repository, QueryBus queryBus) {
        this.repository = repository;
        this.queryBus = queryBus;
    }

    Category create(String userId, String name, String color, String icon) {
        // межмодульная проверка: категорию можно привязать только к существующему пользователю
        queryBus.ask(new GetUserByIdQuery(userId));

        String strippedName = name.strip();
        String normalizedName = normalizeName(strippedName);
        if (repository.existsByUserIdAndNormalizedName(userId, normalizedName)) {
            throw new CategoryAlreadyExistsException(strippedName);
        }
        return save(new Category(userId, strippedName, normalizedName, normalizeColor(color), icon), strippedName);
    }

    List<Category> findAllByUser(String userId) {
        return repository.findAllByUserIdOrderByNormalizedNameAsc(userId);
    }

    Category getOwned(String userId, String categoryId) {
        return repository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
    }

    Category update(String userId, String categoryId, String name, String color, String icon) {
        Category category = getOwned(userId, categoryId);
        String strippedName = name.strip();
        String normalizedName = normalizeName(strippedName);
        // переименование только в другом регистре («еда» → «Еда») — не конфликт с самой собой
        if (!normalizedName.equals(category.getNormalizedName())
                && repository.existsByUserIdAndNormalizedName(userId, normalizedName)) {
            throw new CategoryAlreadyExistsException(strippedName);
        }
        category.update(strippedName, normalizedName, normalizeColor(color), icon);
        return save(category, strippedName);
    }

    void delete(String userId, String categoryId) {
        Category category = getOwned(userId, categoryId);
        // межмодульная проверка: транзакции не должны ссылаться на удалённую категорию
        if (queryBus.ask(new ExistsTransactionsByCategoryQuery(userId, categoryId))) {
            throw new CategoryInUseException(category.getName());
        }
        repository.delete(category);
    }

    private Category save(Category category, String name) {
        try {
            return repository.save(category);
        } catch (DuplicateKeyException e) {
            // параллельное создание/переименование с тем же именем — сработал уникальный индекс
            throw new CategoryAlreadyExistsException(name);
        }
    }

    static String normalizeName(String name) {
        return name.strip().toLowerCase(Locale.ROOT);
    }

    static String normalizeColor(String color) {
        return color.toUpperCase(Locale.ROOT);
    }
}
