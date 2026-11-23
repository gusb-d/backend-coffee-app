package com.example.backend.dtos

import kotlinx.serialization.Serializable

/** Login with an external provider: the ID token issued by the provider (e.g. Google). */
@Serializable
data class ProviderLoginRequestDto(
    val idToken: String,
)

@Serializable
data class RefreshTokenRequestDto(
    val refreshToken: String,
)
