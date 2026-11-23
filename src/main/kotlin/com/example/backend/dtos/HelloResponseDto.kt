package com.example.backend.dtos

import kotlinx.serialization.Serializable

@Serializable
data class HelloResponseDto(
    val message: String,
    val timestamp: String,
)
