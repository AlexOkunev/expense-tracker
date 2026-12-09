package com.expensetracker.auth;

import com.expensetracker.common.cqrs.CommandBus;
import com.expensetracker.common.cqrs.QueryBus;
import com.expensetracker.user.api.FindUserCredentialsByEmailQuery;
import com.expensetracker.user.api.RegisterUserCommand;
import com.expensetracker.user.api.UserCredentials;
import com.expensetracker.user.api.UserView;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Регистрация и вход. С модулем пользователей общается только через {@link CommandBus}/{@link QueryBus}.
 */
@Service
class AuthService {

    private static final String INVALID_CREDENTIALS = "Неверный email или пароль";

    private final CommandBus commandBus;
    private final QueryBus queryBus;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    AuthService(CommandBus commandBus, QueryBus queryBus, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.commandBus = commandBus;
        this.queryBus = queryBus;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    AuthResponse register(RegisterRequest request) {
        String passwordHash = passwordEncoder.encode(request.password());
        UserView user = commandBus.send(new RegisterUserCommand(request.name(), request.email(), passwordHash));
        return AuthResponse.bearer(jwtService.issue(user), user);
    }

    AuthResponse login(LoginRequest request) {
        UserCredentials credentials = queryBus.ask(new FindUserCredentialsByEmailQuery(request.email()))
                .orElseThrow(() -> new BadCredentialsException(INVALID_CREDENTIALS));
        // одно и то же сообщение для «нет пользователя» и «неверный пароль» — чтобы нельзя было перебирать email
        if (!passwordEncoder.matches(request.password(), credentials.passwordHash()) || !credentials.enabled()) {
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }
        return AuthResponse.bearer(jwtService.issue(credentials.user()), credentials.user());
    }
}
