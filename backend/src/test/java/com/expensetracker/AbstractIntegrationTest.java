package com.expensetracker;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.mongodb.MongoDBContainer;

/**
 * База для интеграционных тестов: один Mongo-контейнер на весь прогон (singleton),
 * чтобы закэшированный Spring-контекст не указывал на остановленный контейнер.
 */
@SpringBootTest(properties = "app.jwt.secret=test-secret-0123456789abcdef0123456789abcdef")
public abstract class AbstractIntegrationTest {

    @ServiceConnection
    static final MongoDBContainer mongo = new MongoDBContainer("mongo:8");

    static {
        mongo.start();
    }
}
