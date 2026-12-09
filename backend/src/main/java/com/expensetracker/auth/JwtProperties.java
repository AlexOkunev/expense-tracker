package com.expensetracker.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Настройки выпуска JWT. Секрет задаётся переменной окружения {@code JWT_SECRET};
 * без него (или если он короче 32 символов) приложение не стартует.
 */
@Validated
@ConfigurationProperties("app.jwt")
public record JwtProperties(
        @NotBlank(message = "задайте JWT_SECRET")
        @Size(min = 32, message = "JWT_SECRET должен быть не короче 32 символов (HS256)")
        String secret,
        @NotNull @DefaultValue("24h") Duration ttl,
        @NotBlank @DefaultValue("expense-tracker") String issuer
) {
}
