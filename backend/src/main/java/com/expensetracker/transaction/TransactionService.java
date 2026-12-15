package com.expensetracker.transaction;

import com.expensetracker.category.api.GetCategoryQuery;
import com.expensetracker.common.cqrs.QueryBus;
import com.expensetracker.transaction.api.FindTransactionsQuery;
import com.expensetracker.transaction.api.GetTransactionSummaryQuery;
import com.expensetracker.transaction.api.InvalidDateRangeException;
import com.expensetracker.transaction.api.TransactionNotFoundException;
import com.expensetracker.transaction.api.TransactionPage;
import com.expensetracker.transaction.api.TransactionSummary;
import com.expensetracker.transaction.api.TransactionSummary.CategoryTotal;
import com.expensetracker.transaction.api.TransactionType;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.TypedAggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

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
        Criteria criteria = userInPeriod(query.userId(), query.from(), query.to());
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

    /** Итоги за период одной агрегацией: суммы по паре «тип + категория», остальное считается из них. */
    TransactionSummary summary(GetTransactionSummaryQuery query) {
        // длинный период — тяжёлая агрегация по всей истории; экранам хватает месяца
        if (query.from() != null && query.to() != null && query.to().isAfter(query.from().plusYears(1).minusDays(1))) {
            throw InvalidDateRangeException.longerThanYear(query.from(), query.to());
        }
        // типизированная агрегация: Spring конвертирует LocalDate в критерии так же, как в обычном find
        TypedAggregation<Transaction> aggregation = Aggregation.newAggregation(Transaction.class,
                Aggregation.match(userInPeriod(query.userId(), query.from(), query.to())),
                Aggregation.group("type", "categoryId").sum("amount").as("total").count().as("count"));

        List<CategoryTotal> categories = mongoTemplate.aggregate(aggregation, Document.class).getMappedResults()
                .stream()
                .map(TransactionService::toCategoryTotal)
                .sorted(Comparator.comparing(CategoryTotal::total).reversed()
                        .thenComparing(CategoryTotal::categoryId))
                .toList();

        BigDecimal income = sumOf(categories, TransactionType.INCOME);
        BigDecimal expense = sumOf(categories, TransactionType.EXPENSE);
        long count = categories.stream().mapToLong(CategoryTotal::count).sum();
        return new TransactionSummary(query.from(), query.to(), income, expense, income.subtract(expense), count,
                categories);
    }

    /** Транзакции пользователя за период; {@code null} в границе — без ограничения с этой стороны. */
    private static Criteria userInPeriod(String userId, LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidDateRangeException(from, to);
        }
        Criteria criteria = Criteria.where("userId").is(userId);
        if (from != null || to != null) {
            Criteria date = criteria.and("date");
            if (from != null) {
                date.gte(from);
            }
            if (to != null) {
                date.lte(to);
            }
        }
        return criteria;
    }

    private static CategoryTotal toCategoryTotal(Document group) {
        // group(a, b) кладёт ключи группировки в _id, а Spring при маппинге поднимает их на верхний уровень
        Document id = group.get("_id") instanceof Document nested ? nested : group;
        return new CategoryTotal(id.getString("categoryId"), TransactionType.valueOf(id.getString("type")),
                normalizeAmount(toBigDecimal(group.get("total"))), ((Number) group.get("count")).longValue());
    }

    private static BigDecimal toBigDecimal(Object value) {
        if (value instanceof Decimal128 decimal) {
            return decimal.bigDecimalValue();
        }
        if (value instanceof Number number) {
            return new BigDecimal(number.toString());
        }
        return BigDecimal.ZERO;
    }

    private static BigDecimal sumOf(List<CategoryTotal> categories, TransactionType type) {
        return categories.stream()
                .filter(total -> total.type() == type)
                .map(CategoryTotal::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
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
