package com.example.backend.models;

public record AuthTokens(String accessToken, String refreshToken, long accessTokenExpiresInSeconds) {
}
