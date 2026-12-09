package com.expensetracker.auth;

import com.expensetracker.user.api.UserView;

import java.time.Instant;

public record AuthResponse(String accessToken, String tokenType, Instant expiresAt, UserView user) {

    static AuthResponse bearer(JwtService.IssuedToken token, UserView user) {
        return new AuthResponse(token.value(), "Bearer", token.expiresAt(), user);
    }
}
