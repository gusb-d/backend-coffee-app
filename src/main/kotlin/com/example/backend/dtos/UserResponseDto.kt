package com.example.backend.dtos

import kotlinx.serialization.Serializable

@Serializable
data class UserResponseDto(
    val id: String,
    val email: String,
    val fullName: String,
    val role: String,
    val createdAt: String,
)
