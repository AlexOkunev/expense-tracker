package com.expensetracker.user;

import com.expensetracker.common.cqrs.QueryBus;
import com.expensetracker.user.api.GetUserByIdQuery;
import com.expensetracker.user.api.UserView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Пользователи")
class UserController {

    private final QueryBus queryBus;

    UserController(QueryBus queryBus) {
        this.queryBus = queryBus;
    }

    @GetMapping("/me")
    @Operation(summary = "Текущий пользователь")
    UserView me(@AuthenticationPrincipal Jwt jwt) {
        return queryBus.ask(new GetUserByIdQuery(jwt.getSubject()));
    }
}
