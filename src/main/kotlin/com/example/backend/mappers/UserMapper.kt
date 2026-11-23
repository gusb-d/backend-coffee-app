package com.example.backend.mappers

import com.example.backend.database.tables.UsersTable
import com.example.backend.dtos.UserResponseDto
import com.example.backend.models.User
import org.jetbrains.exposed.sql.ResultRow

fun ResultRow.toUser(): User = User(
    id = this[UsersTable.id].value,
    email = this[UsersTable.email],
    fullName = this[UsersTable.fullName],
    avatarUrl = this[UsersTable.avatarUrl],
    role = this[UsersTable.role],
    isActive = this[UsersTable.isActive],
    lastLoginAt = this[UsersTable.lastLoginAt]?.toInstant(),
    createdAt = this[UsersTable.createdAt].toInstant(),
    updatedAt = this[UsersTable.updatedAt].toInstant(),
)

fun User.toResponseDto(): UserResponseDto = UserResponseDto(
    id = id.toString(),
    email = email,
    fullName = fullName,
    avatarUrl = avatarUrl,
    role = role.name,
    lastLoginAt = lastLoginAt?.toString(),
    createdAt = createdAt.toString(),
)
