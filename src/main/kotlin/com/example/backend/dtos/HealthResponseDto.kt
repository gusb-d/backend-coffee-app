package com.example.backend.dtos

import kotlinx.serialization.Serializable

@Serializable
data class HealthResponseDto(
    val status: String,
    val database: String,
    val timestamp: String,
)
