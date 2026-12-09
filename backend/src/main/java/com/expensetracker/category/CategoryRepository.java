package com.expensetracker.category;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

interface CategoryRepository extends MongoRepository<Category, String> {

    /** Сортировка по нормализованному имени — чтобы порядок не зависел от регистра. */
    List<Category> findAllByUserIdOrderByNormalizedNameAsc(String userId);

    /** Поиск с проверкой владельца: чужая категория неотличима от несуществующей. */
    Optional<Category> findByIdAndUserId(String id, String userId);

    boolean existsByUserIdAndNormalizedName(String userId, String normalizedName);
}
