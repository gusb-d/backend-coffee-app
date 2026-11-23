package com.example.backend.models

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val accessTokenExpiresInSeconds: Long,
)

data class AuthSession(
    val tokens: AuthTokens,
    val user: User,
)
