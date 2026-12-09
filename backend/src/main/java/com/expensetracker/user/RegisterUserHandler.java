package com.expensetracker.user;

import com.expensetracker.common.cqrs.CommandHandler;
import com.expensetracker.user.api.RegisterUserCommand;
import com.expensetracker.user.api.UserView;
import org.springframework.stereotype.Component;

@Component
class RegisterUserHandler implements CommandHandler<RegisterUserCommand, UserView> {

    private final UserService userService;

    RegisterUserHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public UserView handle(RegisterUserCommand command) {
        return userService.register(command.name(), command.email(), command.passwordHash()).toView();
    }
}
