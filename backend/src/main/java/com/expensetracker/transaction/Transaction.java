package com.expensetracker.transaction;

import com.expensetracker.transaction.api.TransactionType;
import com.expensetracker.transaction.api.TransactionView;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Транзакция (доход или расход) пользователя в одной из его категорий.
 * <p>
 * Индекс {@code userId + date} обслуживает список и фильтр по периоду, {@code userId + categoryId} —
 * фильтр по категории и проверку «в категории есть транзакции» перед её удалением.
 */
@Document("transactions")
@CompoundIndexes({
        @CompoundIndex(name = "user_date", def = "{'userId': 1, 'date': -1, 'createdAt': -1}"),
        @CompoundIndex(name = "user_category", def = "{'userId': 1, 'categoryId': 1}")
})
class Transaction {

    @Id
    private String id;

    private String userId;

    private TransactionType type;

    /** Decimal128, а не double — чтобы не терять копейки. */
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal amount;

    private String categoryId;

    private LocalDate date;

    private String description;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Version
    private Long version;

    protected Transaction() {
    }

    Transaction(String userId, TransactionType type, BigDecimal amount, String categoryId,
                LocalDate date, String description) {
        this.userId = userId;
        update(type, amount, categoryId, date, description);
    }

    void update(TransactionType type, BigDecimal amount, String categoryId, LocalDate date, String description) {
        this.type = type;
        this.amount = amount;
        this.categoryId = categoryId;
        this.date = date;
        this.description = description;
    }

    TransactionView toView() {
        return new TransactionView(id, type, amount, categoryId, date, description, createdAt);
    }
}
