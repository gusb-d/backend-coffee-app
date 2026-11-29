package com.example.backend.auth.model;

import com.example.backend.user.model.User;

public record AuthSession(AuthTokens tokens, User user) {
}
