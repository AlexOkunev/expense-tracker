package com.expensetracker.user;

import com.expensetracker.common.cqrs.QueryHandler;
import com.expensetracker.user.api.GetUserByIdQuery;
import com.expensetracker.user.api.UserView;
import org.springframework.stereotype.Component;

@Component
class GetUserByIdHandler implements QueryHandler<GetUserByIdQuery, UserView> {

    private final UserService userService;

    GetUserByIdHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public UserView handle(GetUserByIdQuery query) {
        return userService.getById(query.id()).toView();
    }
}
