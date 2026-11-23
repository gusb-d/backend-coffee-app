package com.example.backend.dtos

import kotlinx.serialization.Serializable

@Serializable
data class AuthProviderResponseDto(
    val provider: String,
    val clientId: String,
)
