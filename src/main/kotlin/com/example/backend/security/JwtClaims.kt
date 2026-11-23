package com.example.backend.security

object JwtClaims {
    const val EMAIL = "email"
    const val ROLE = "role"
    const val TOKEN_TYPE = "tokenType"
}

enum class TokenType(val value: String) {
    ACCESS("access"),
    REFRESH("refresh"),
}
