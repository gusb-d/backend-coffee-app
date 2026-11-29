package com.example.backend.auth.service;

import com.example.backend.auth.model.AuthTokens;
import com.example.backend.user.model.User;

import java.util.UUID;

public interface TokenService {

    AuthTokens generateTokens(User user);

    /**
     * Validates a refresh token and returns the id of the user it belongs to.
     *
     * @throws com.example.backend.common.exception.UnauthorizedException when the token is not valid
     */
    UUID verifyRefreshToken(String refreshToken);
}
