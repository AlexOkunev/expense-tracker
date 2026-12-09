package com.expensetracker.category;

import com.expensetracker.AbstractIntegrationTest;
import com.expensetracker.category.api.CategoryNotFoundException;
import com.expensetracker.category.api.CategoryView;
import com.expensetracker.category.api.CreateCategoryCommand;
import com.expensetracker.category.api.FindCategoriesByUserQuery;
import com.expensetracker.category.api.GetCategoryQuery;
import com.expensetracker.common.cqrs.CommandBus;
import com.expensetracker.common.cqrs.QueryBus;
import com.expensetracker.user.api.RegisterUserCommand;
import com.expensetracker.user.api.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Контракт {@code category.api} так, как им будут пользоваться другие модули, — только через шины.
 */
class CategoryQueryBusTests extends AbstractIntegrationTest {

    @Autowired
    CommandBus commandBus;

    @Autowired
    QueryBus queryBus;

    @Autowired
    MongoTemplate mongo;

    private String aliceId;
    private String bobId;

    @BeforeEach
    void setUp() {
        mongo.remove(new Query(), "users");
        mongo.remove(new Query(), "categories");
        mongo.remove(new Query(), "transactions");
        aliceId = commandBus.send(new RegisterUserCommand("Alice", "alice@example.com", "hash")).id();
        bobId = commandBus.send(new RegisterUserCommand("Bob", "bob@example.com", "hash")).id();
    }

    @Test
    void getCategoryReturnsOwnCategory() {
        CategoryView created = commandBus.send(new CreateCategoryCommand(aliceId, "Еда", "#00ff00", "apple"));

        CategoryView found = queryBus.ask(new GetCategoryQuery(aliceId, created.id()));

        // createdAt не сравниваем: Mongo хранит время с точностью до миллисекунд
        assertThat(found).usingRecursiveComparison().ignoringFields("createdAt").isEqualTo(created);
        assertThat(found.color()).isEqualTo("#00FF00");
        assertThat(found.createdAt()).isNotNull();
    }

    @Test
    void getCategoryOfAnotherUserThrowsNotFound() {
        CategoryView bobCategory = commandBus.send(new CreateCategoryCommand(bobId, "Еда", "#000000", "apple"));

        assertThatThrownBy(() -> queryBus.ask(new GetCategoryQuery(aliceId, bobCategory.id())))
                .isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void findCategoriesByUserReturnsOnlyOwn() {
        commandBus.send(new CreateCategoryCommand(aliceId, "Еда", "#000000", "apple"));
        commandBus.send(new CreateCategoryCommand(bobId, "Транспорт", "#000000", "car"));

        assertThat(queryBus.ask(new FindCategoriesByUserQuery(aliceId)))
                .extracting(CategoryView::name)
                .containsExactly("Еда");
    }

    @Test
    void createForUnknownUserThrowsUserNotFound() {
        // CategoryService.create проверяет пользователя через QueryBus — межмодульный вызов изнутри обработчика
        assertThatThrownBy(() -> commandBus.send(
                new CreateCategoryCommand("000000000000000000000000", "Еда", "#000000", "apple")))
                .isInstanceOf(UserNotFoundException.class);
        assertThat(mongo.count(new Query(), "categories")).isZero();
    }
}
