package com.example.backend.services;

import com.example.backend.models.AuthTokens;
import com.example.backend.models.User;

import java.util.UUID;

public interface TokenService {

    AuthTokens generateTokens(User user);

    /**
     * Validates a refresh token and returns the id of the user it belongs to.
     *
     * @throws com.example.backend.exceptions.UnauthorizedException when the token is not valid
     */
    UUID verifyRefreshToken(String refreshToken);
}
