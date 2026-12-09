package com.expensetracker.user;

import com.expensetracker.common.cqrs.QueryHandler;
import com.expensetracker.user.api.FindUserCredentialsByEmailQuery;
import com.expensetracker.user.api.UserCredentials;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
class FindUserCredentialsByEmailHandler
        implements QueryHandler<FindUserCredentialsByEmailQuery, Optional<UserCredentials>> {

    private final UserService userService;

    FindUserCredentialsByEmailHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public Optional<UserCredentials> handle(FindUserCredentialsByEmailQuery query) {
        return userService.findByEmail(query.email())
                .map(user -> new UserCredentials(user.toView(), user.getPasswordHash(), user.isEnabled()));
    }
}
