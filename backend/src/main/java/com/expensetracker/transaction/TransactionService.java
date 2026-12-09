package com.expensetracker.transaction;

import com.expensetracker.category.api.GetCategoryQuery;
import com.expensetracker.common.cqrs.QueryBus;
import com.expensetracker.transaction.api.FindTransactionsQuery;
import com.expensetracker.transaction.api.InvalidDateRangeException;
import com.expensetracker.transaction.api.TransactionNotFoundException;
import com.expensetracker.transaction.api.TransactionPage;
import com.expensetracker.transaction.api.TransactionType;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Внутренняя логика модуля транзакций. Вызывается только из обработчиков команд/запросов;
 * другие модули обращаются к транзакциям через {@code transaction.api}.
 */
@Service
class TransactionService {

    private final TransactionRepository repository;
    private final MongoTemplate mongoTemplate;
    private final QueryBus queryBus;

    TransactionService(TransactionRepository repository, MongoTemplate mongoTemplate, QueryBus queryBus) {
        this.repository = repository;
        this.mongoTemplate = mongoTemplate;
        this.queryBus = queryBus;
    }

    Transaction create(String userId, TransactionType type, BigDecimal amount, String categoryId,
                       LocalDate date, String description) {
        requireOwnedCategory(userId, categoryId);
        return repository.save(new Transaction(userId, type, normalizeAmount(amount), categoryId, date,
                normalizeDescription(description)));
    }

    Transaction getOwned(String userId, String transactionId) {
        return repository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));
    }

    Transaction update(String userId, String transactionId, TransactionType type, BigDecimal amount,
                       String categoryId, LocalDate date, String description) {
        Transaction transaction = getOwned(userId, transactionId);
        requireOwnedCategory(userId, categoryId);
        transaction.update(type, normalizeAmount(amount), categoryId, date, normalizeDescription(description));
        return repository.save(transaction);
    }

    void delete(String userId, String transactionId) {
        repository.delete(getOwned(userId, transactionId));
    }

    boolean existsByCategory(String userId, String categoryId) {
        return repository.existsByUserIdAndCategoryId(userId, categoryId);
    }

    TransactionPage find(FindTransactionsQuery query) {
        if (query.from() != null && query.to() != null && query.from().isAfter(query.to())) {
            throw new InvalidDateRangeException(query.from(), query.to());
        }

        Criteria criteria = Criteria.where("userId").is(query.userId());
        if (query.from() != null || query.to() != null) {
            Criteria date = criteria.and("date");
            if (query.from() != null) {
                date.gte(query.from());
            }
            if (query.to() != null) {
                date.lte(query.to());
            }
        }
        if (query.categoryId() != null) {
            criteria.and("categoryId").is(query.categoryId());
        }
        if (query.type() != null) {
            criteria.and("type").is(query.type());
        }

        long total = mongoTemplate.count(new Query(criteria), Transaction.class);
        Query pageQuery = new Query(criteria)
                .with(Sort.by(Sort.Order.desc("date"), Sort.Order.desc("createdAt"), Sort.Order.desc("_id")))
                .skip((long) query.page() * query.size())
                .limit(query.size());
        var items = mongoTemplate.find(pageQuery, Transaction.class).stream()
                .map(Transaction::toView)
                .toList();
        int totalPages = (int) ((total + query.size() - 1) / query.size());
        return new TransactionPage(items, query.page(), query.size(), total, totalPages);
    }

    /** Межмодульная проверка: транзакцию можно привязать только к своей категории. */
    private void requireOwnedCategory(String userId, String categoryId) {
        queryBus.ask(new GetCategoryQuery(userId, categoryId));
    }

    static BigDecimal normalizeAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    static String normalizeDescription(String description) {
        if (description == null) {
            return null;
        }
        String stripped = description.strip();
        return stripped.isEmpty() ? null : stripped;
    }
}
