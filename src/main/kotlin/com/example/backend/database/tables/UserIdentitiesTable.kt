package com.example.backend.database.tables

import com.example.backend.models.AuthProvider
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.javatime.timestampWithTimeZone

object UserIdentitiesTable : UUIDTable(name = "user_identities", columnName = "id") {
    val userId = reference("user_id", UsersTable, onDelete = ReferenceOption.CASCADE)
    val provider = enumerationByName("provider", 30, AuthProvider::class)
    val providerSubject = varchar("provider_subject", 255)
    val email = varchar("email", 255)
    val createdAt = timestampWithTimeZone("created_at")
    val lastUsedAt = timestampWithTimeZone("last_used_at")

    init {
        uniqueIndex("uk_user_identities_provider_subject", provider, providerSubject)
    }
}
