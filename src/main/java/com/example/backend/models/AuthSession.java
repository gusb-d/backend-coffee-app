package com.example.backend.models;

public record AuthSession(AuthTokens tokens, User user) {
}
