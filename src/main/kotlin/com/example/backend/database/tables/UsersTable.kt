package com.example.backend.database.tables

import com.example.backend.models.UserRole
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.timestampWithTimeZone

object UsersTable : UUIDTable(name = "users", columnName = "id") {
    val email = varchar("email", 255).uniqueIndex("uk_users_email")
    val fullName = varchar("full_name", 150)
    val avatarUrl = varchar("avatar_url", 500).nullable()
    val role = enumerationByName("role", 30, UserRole::class)
    val isActive = bool("is_active")
    val lastLoginAt = timestampWithTimeZone("last_login_at").nullable()
    val createdAt = timestampWithTimeZone("created_at")
    val updatedAt = timestampWithTimeZone("updated_at")
}
