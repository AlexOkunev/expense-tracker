package com.expensetracker.category;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Тело запроса на создание ({@code POST}) и полную замену ({@code PUT}) категории.
 */
public record CategoryRequest(
        @NotBlank @Size(max = 50)
        @Schema(example = "Продукты")
        String name,

        @NotNull @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "должен быть в формате #RRGGBB")
        @Schema(example = "#4CAF50")
        String color,

        @NotNull @Size(max = 50)
        @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "должен быть идентификатором иконки в kebab-case")
        @Schema(example = "shopping-cart", description = "Идентификатор иконки lucide")
        String icon
) {
}
