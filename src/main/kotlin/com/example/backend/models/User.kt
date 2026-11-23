package com.example.backend.models

import java.time.Instant
import java.util.UUID

enum class UserRole { USER, ADMIN }

data class User(
    val id: UUID,
    val email: String,
    val fullName: String,
    val avatarUrl: String?,
    val role: UserRole,
    val isActive: Boolean,
    val lastLoginAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

data class NewUser(
    val email: String,
    val fullName: String,
    val avatarUrl: String?,
    val role: UserRole = UserRole.USER,
)
