package com.expensetracker.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * Включает заполнение {@code @CreatedDate}/{@code @LastModifiedDate} в документах.
 */
@Configuration
@EnableMongoAuditing
public class MongoConfig {
}
