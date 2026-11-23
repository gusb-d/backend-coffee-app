package com.example.backend.dtos

import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class ErrorResponseDto(
    val status: Int,
    val error: String,
    val message: String,
    val details: Map<String, String>? = null,
    val timestamp: String = Instant.now().toString(),
)
