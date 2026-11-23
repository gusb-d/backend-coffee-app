package com.example.backend.services

import com.auth0.jwt.interfaces.JWTVerifier
import com.example.backend.models.AuthTokens
import com.example.backend.models.User
import java.util.UUID

interface TokenService {
    fun generateTokens(user: User): AuthTokens
    fun accessTokenVerifier(): JWTVerifier

    /** Validates a refresh token and returns the user id it belongs to. */
    fun verifyRefreshToken(refreshToken: String): UUID
}
