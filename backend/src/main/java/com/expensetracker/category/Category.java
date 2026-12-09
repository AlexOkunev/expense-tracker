package com.expensetracker.category;

import com.expensetracker.category.api.CategoryView;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Категория трат, привязанная к пользователю. Имя уникально в рамках пользователя без учёта регистра —
 * за это отвечает составной уникальный индекс по {@code userId + normalizedName}; он же покрывает выборку по {@code userId}.
 */
@Document("categories")
@CompoundIndex(name = "user_name_uq", def = "{'userId': 1, 'normalizedName': 1}", unique = true)
class Category {

    @Id
    private String id;

    private String userId;

    private String name;

    /** {@code name} в нижнем регистре — см. {@link CategoryService#normalizeName(String)}. */
    private String normalizedName;

    private String color;

    private String icon;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Version
    private Long version;

    protected Category() {
    }

    Category(String userId, String name, String normalizedName, String color, String icon) {
        this.userId = userId;
        this.name = name;
        this.normalizedName = normalizedName;
        this.color = color;
        this.icon = icon;
    }

    void update(String name, String normalizedName, String color, String icon) {
        this.name = name;
        this.normalizedName = normalizedName;
        this.color = color;
        this.icon = icon;
    }

    CategoryView toView() {
        return new CategoryView(id, name, color, icon, createdAt);
    }

    String getId() {
        return id;
    }

    String getUserId() {
        return userId;
    }

    String getName() {
        return name;
    }

    String getNormalizedName() {
        return normalizedName;
    }

    String getColor() {
        return color;
    }

    String getIcon() {
        return icon;
    }
}
