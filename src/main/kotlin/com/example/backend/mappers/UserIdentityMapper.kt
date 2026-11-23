package com.example.backend.mappers

import com.example.backend.database.tables.UserIdentitiesTable
import com.example.backend.models.UserIdentity
import org.jetbrains.exposed.sql.ResultRow

fun ResultRow.toUserIdentity(): UserIdentity = UserIdentity(
    id = this[UserIdentitiesTable.id].value,
    userId = this[UserIdentitiesTable.userId].value,
    provider = this[UserIdentitiesTable.provider],
    providerSubject = this[UserIdentitiesTable.providerSubject],
    email = this[UserIdentitiesTable.email],
    createdAt = this[UserIdentitiesTable.createdAt].toInstant(),
    lastUsedAt = this[UserIdentitiesTable.lastUsedAt].toInstant(),
)
