package com.example.backend.auth.model;

public record AuthTokens(String accessToken, String refreshToken, long accessTokenExpiresInSeconds) {
}
