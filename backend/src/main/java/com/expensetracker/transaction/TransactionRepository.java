package com.expensetracker.transaction;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

interface TransactionRepository extends MongoRepository<Transaction, String> {

    /** Поиск с проверкой владельца: чужая транзакция неотличима от несуществующей. */
    Optional<Transaction> findByIdAndUserId(String id, String userId);

    boolean existsByUserIdAndCategoryId(String userId, String categoryId);
}
